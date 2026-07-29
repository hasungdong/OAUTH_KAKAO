package org.example.oauth_kakao.config.oauth2;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;

@Component
public class MyLoginSuccessHandler implements AuthenticationSuccessHandler {


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        // 1. CustomOAuth2UserService 에서 리턴한 oAuth2User 객체가 이 자리로 자동 배달되어 들어옵니다.
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();
        Long kakaoId = (Long) attributes.get("id");
        System.out.println(kakaoId);

        // 2. 여기서 드디어 우리가 기존에 만들었던 자체 JWT 토큰을 구워냅니다!
//        String myAccessToken = jwtProvider.createAccessToken(kakaoId);
//        String myRefreshToken = jwtProvider.createRefreshToken(kakaoId);

        // 3. 레디스에 RT_STAT:ALIVE 박아두고
//        redisTemplate.opsForValue().set("RT_STAT:" + kakaoId, "ALIVE");

        // 4. 리스폰스 객체를 사용해서 프론트엔드(index.html 등) 주소로 토큰을 실어서 던져버립니다.
        // 예: 리다이렉트 주소 뒤에 쿼리스트링으로 토큰을 붙여서 보내거나 쿠키에 심어 보냄
//        response.sendRedirect("http://localhost:8080/home?accessToken=" + myAccessToken);

        // 카카오가 준 프로필 맵에서 닉네임 추출
        Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
        String nickname = (String) properties.get("nickname");

        // 프론트엔드 상태 체크용 한글 인코딩 쿠키 발급
        String encodedNickname = URLEncoder.encode(nickname, "UTF-8");
        Cookie loginCookie = new Cookie("user_name", encodedNickname);
        loginCookie.setPath("/");
        response.addCookie(loginCookie);

        // 🌟 로그인 완료 후 메인 index.html 페이지로 튕기기
        response.sendRedirect("http://localhost:8080/");
    }
}
