package com.scaler.userservice.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMapAdapter;

import com.scaler.userservice.dtos.UserDto;
import com.scaler.userservice.models.Role;
import com.scaler.userservice.models.Session;
import com.scaler.userservice.models.SessionStatus;
import com.scaler.userservice.models.User;
import com.scaler.userservice.repositories.SessionRepository;
import com.scaler.userservice.repositories.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;

@Service
public class AuthService {
	private UserRepository userRepository;
	private SessionRepository sessionRepository;
	private BCryptPasswordEncoder bCryptPasswordEncoder;
    private static final SecretKey JWT_KEY =
            Jwts.SIG.HS256.key().build();

	public AuthService(UserRepository userRepository, SessionRepository sessionRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
		this.userRepository = userRepository;
		this.sessionRepository = sessionRepository;
		this.bCryptPasswordEncoder = bCryptPasswordEncoder;
	}

	public ResponseEntity<UserDto> login(String email, String password) {
		Optional<User> userOptional = userRepository.findByEmail(email);

		if (userOptional.isEmpty()) {
//            return this.signUp(email, password); //if user doesn't exist then go to signup page
			return null;
		}

		User user = userOptional.get();

//		if(!user.getPassword().equals(password)){ //bcos password is not as it is it is encrypted
//			return null;
//		}

		if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
			throw new RuntimeException("Wrong username password");
////            return null;
		}

		String token = RandomStringUtils.randomAlphanumeric(30);

		MacAlgorithm alg = Jwts.SIG.HS256; //or HS384 or HS256
		//SecretKey key = alg.key().build();

		Map<String, Object>  jsonForJwt = new HashMap<>();
		jsonForJwt.put("email", user.getEmail());
//        jsonForJwt.put("roles", user.getRoles());
		jsonForJwt.put("createdAt", new Date());
		jsonForJwt.put("expiryAt", new Date(LocalDate.now().plusDays(3).toEpochDay()));

//
//
		token = Jwts.builder()
					.claims(jsonForJwt)
					.signWith(JWT_KEY, alg)
					.compact();
//claims are nothing but the data putting inside jwt
		Session session = new Session();
		session.setSessionStatus(SessionStatus.ACTIVE);
		session.setToken(token);
		session.setUser(user);
		sessionRepository.save(session);

		UserDto userDto = UserDto.from(user);

//        Map<String, String> headers = new HashMap<>();
//        headers.put(HttpHeaders.SET_COOKIE, token);

		MultiValueMapAdapter<String, String> headers = new MultiValueMapAdapter<>(new HashMap<>());
		headers.add(HttpHeaders.SET_COOKIE, "auth-token:" + token);



		ResponseEntity<UserDto> response = new ResponseEntity<>(userDto, headers, HttpStatus.OK);
//        response.getHeaders().add(HttpHeaders.SET_COOKIE, token);

		return response;
	}

	public ResponseEntity<Void> logout(String token, Long userId) {
		Optional<Session> sessionOptional = sessionRepository.findByTokenAndUser_Id(token, userId);

		if (sessionOptional.isEmpty()) {
			return null;
		}

		Session session = sessionOptional.get();

		session.setSessionStatus(SessionStatus.ENDED);

		sessionRepository.save(session);

		return ResponseEntity.ok().build();
	}

	public UserDto signUp(String email, String password){
		User user = new User();
		user.setEmail(email);
		//we cannot save the password as it is we encrypt the password
		//user.setPassword(password);
		user.setPassword(bCryptPasswordEncoder.encode(password));

		User savedUser = userRepository.save(user);
		return UserDto.from(savedUser);
	}

	public SessionStatus validate(String token) {
        // 🚫 no Bearer handling here anymore
		Optional<Session> sessionOptional = sessionRepository.findByToken(token);

        if (sessionOptional.isEmpty()) {
			return SessionStatus.ENDED;
		}

		Session session = sessionOptional.get();

		if (!session.getSessionStatus().equals(SessionStatus.ACTIVE)) {
			return SessionStatus.ENDED;
		}

		try {
//			// ✅ Parse JWT claims
//			Jws<Claims> claimsJws = Jwts.parser()
//										.build()
//										.parseSignedClaims(token);
//
//			Date createdAt = (Date) claimsJws.getPayload().get("createdAt");
//
//			// Expire after 3 days
//			long threeDaysMs = 3L * 24 * 60 * 60 * 1000;
//			if (createdAt.getTime() + threeDaysMs < System.currentTimeMillis()) {
//				return SessionStatus.ENDED;
//			}
            Jwts.parser()
                    .verifyWith(JWT_KEY)
                    .build()
                    .parseSignedClaims(token);

        } catch (Exception e) {
			return SessionStatus.ENDED; // invalid token format or parsing failed
		}

		return SessionStatus.ACTIVE;
	}

//	public SessionStatus validate(String token, Long userId){
//		Optional<Session> sessionOptional = sessionRepository.findByTokenAndUser_Id(token, userId);
//		if(sessionOptional.isEmpty()){
//			return SessionStatus.ENDED;
//		}
//		Session session = sessionOptional.get();
//
//		if(!session.getSessionStatus().equals(SessionStatus.ACTIVE)){
//			return SessionStatus.ENDED;
//		}
//
//		Jws<Claims> claimsJws = Jwts.parser()
//									.build()
//									.parseSignedClaims(token);
//
//		String email = (String) claimsJws.getPayload().get("email");
//		List<Role> roles = (List<Role>) claimsJws.getPayload().get("roles");
//		//Date createdAt = (Date) claimsJws.getPayload().get("createdAt");
//        Long createdAtMillis = claimsJws.getPayload().get("createdAt", Long.class);
//        if (createdAtMillis == null) {
//            return SessionStatus.ENDED;
//        }
//        Date createdAt = new Date(createdAtMillis);
//
//
//
////		if (createdAt.before(new Date())) {  //like if session is created at 3 days ago it will end the session
////			return SessionStatus.ENDED;
////		}
//		long threeDaysMs = 3L * 24 * 60 * 60 * 1000;
//		// Check if token/session is older than 3 days
//		if (createdAt.getTime() + threeDaysMs < System.currentTimeMillis()) {
//			return SessionStatus.ENDED; // token/session expired
//		}
//		return SessionStatus.ACTIVE;
//	}
	//here we can check whether token is validated or not
	//but if token is validated but we could not get the infor of the user like the roles of user, email etc for that
	//we need seperate request to db e.g.
	/// GET /products/1 -> abcd1234abcd
//        /authentication/validate/abcd1234abcd>u_id=12 -> true
// if the token is any random strong, we will first need to make
// a db call to validate the token
// and then another call to get the details of the user
	// but if we have jwt token we have all the infor in that so if we use jwt we can call db just for once
}

//(generally, not in our project) during the login auth sessionId is sending & whenever we go to any page auth sessionId is send with the reqeust
//so if we delete the auth sessionId it considered the logout if we refresh the page it logout

//we can make our token more secure by adding ip address etc