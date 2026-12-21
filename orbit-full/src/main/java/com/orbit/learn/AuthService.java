package com.orbit.learn;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static class Otp {
        final String code; final Instant expires; int tries;
        Otp(String code, Instant expires) { this.code = code; this.expires = expires; }
    }

    private final Map<String, Otp> otps = new ConcurrentHashMap<>();   // in memory: fine for one server
    private final SecureRandom rnd = new SecureRandom();
    private final UserRepo users;
    private final SessionRepo sessions;
    private final MissionRepo missions;
    private final ObjectProvider<JavaMailSender> mail;
    private final String from;
    private final String mailPassword;

    public AuthService(UserRepo users, SessionRepo sessions, MissionRepo missions,
                       ObjectProvider<JavaMailSender> mail,
                       @Value("${spring.mail.username:}") String from,
                       @Value("${spring.mail.password:}") String mailPassword) {
        this.users = users; this.sessions = sessions; this.missions = missions;
        this.mail = mail; this.from = from; this.mailPassword = mailPassword;
    }

    public static String normalize(String email) {
        String e = email.trim().toLowerCase();
        if (!e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
        return e;
    }

    public boolean sendOtp(String email) {
        String code = String.format("%06d", rnd.nextInt(1_000_000));
        JavaMailSender sender = mail.getIfAvailable();
        boolean emailConfigured = sender != null && !from.isBlank() && !mailPassword.isBlank();
        if (!emailConfigured) {
            otps.put(email, new Otp(code, Instant.now().plusSeconds(300)));
            System.out.println("\n[ORBIT DEV MODE] Email is not configured. Login code for " + email + " is: " + code + "\n");
            return false;
        }
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from);
            m.setTo(email);
            m.setSubject("Your Orbit Learn login code");
            m.setText("Your Orbit Learn login code is " + code + ". It expires in 5 minutes. If you did not request it, ignore this email.");
            sender.send(m);
            otps.put(email, new Otp(code, Instant.now().plusSeconds(300)));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Gmail could not send the OTP. Check MAIL_USER, MAIL_PASSWORD and your Gmail App Password.");
        }
    }

    public Map<String, Object> verify(String email, String code, String name) {
        Otp o = otps.get(email);
        if (o == null || Instant.now().isAfter(o.expires)) {
            otps.remove(email);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code expired. Please request a new one.");
        }
        if (++o.tries > 5) {
            otps.remove(email);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong tries. Request a new code.");
        }
        if (!MessageDigest.isEqual(o.code.getBytes(StandardCharsets.UTF_8), code.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong code. Try again.");
        }
        otps.remove(email);

        AppUser u = users.findByEmail(email).orElseGet(() -> createUser(email, name));
        byte[] b = new byte[32];
        rnd.nextBytes(b);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        sessions.save(new UserSession(Hashing.sha256(token), u.id, Instant.now().plusSeconds(30L * 24 * 3600)));
        return Map.of("token", token, "name", u.name, "email", u.email);
    }

    private AppUser createUser(String email, String name) {
        AppUser u = new AppUser();
        u.email = email;
        u.name = (name == null || name.isBlank()) ? email.substring(0, email.indexOf('@')) : name.trim();
        u = users.save(u);
        List<Mission> list = new ArrayList<>();
        for (DefaultMissions.Seed d : DefaultMissions.ALL) {
            Mission m = new Mission();
            m.userId = u.id; m.category = d.category(); m.topicKey = d.key();
            m.title = d.title(); m.description = d.description(); m.solution = d.solution();
            list.add(m);
        }
        missions.saveAll(list);
        return u;
    }

    public void logout(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            sessions.deleteById(Hashing.sha256(header.substring(7)));
        }
    }

    public Map<String, String> me(long userId) {
        AppUser u = users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("name", u.name, "email", u.email);
    }
}
