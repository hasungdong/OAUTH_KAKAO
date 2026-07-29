package org.example.oauth_kakao.config;

import lombok.RequiredArgsConstructor;
import org.example.oauth_kakao.config.oauth2.CustomOAuth2UserService;
import org.example.oauth_kakao.config.oauth2.MyLoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final MyLoginSuccessHandler myLoginSuccessHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // API 서버이므로 CSRF 비활성화
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()  // 일단 전체 경로 패스
                )
                // 스프링 시큐리티가 제공하는 내장 OAuth2 소셜 로그인 기능을 활성화하는 구간
                // 🌟 핵심: 소셜 로그인 기능을 활성화하고, 완료되면 내 커스텀 서비스로 넘겨라!
                // 이 옵션이 켜지는 순간, 컨트롤러가 없어도 /oauth2/authorization/{registrationId} 주소를
                // 시큐리티 내장 필터가 가상으로 가로채서 감시하기 시작한다.
                .oauth2Login(oauth -> oauth
                        // 카카오 서버와의 소셜 로그인 인증(토큰 교환)이 백단에서 성공적으로 완료된 후,
                        // "최종 사용자 정보(Profile 데이터)를 가져오는 엔드포인트 규격"을 설정하겠다는 선언
                        .userInfoEndpoint(userInfo -> userInfo
                                // 카카오에서 받아온 싱싱한 유저 정보 JSON Map 덩어리를
                                // 스프링이 그냥 끝내지 말고, 내가 커스텀하게 만든 'customOAuth2UserService'의
                                // loadUser() 메서드로 배달해줘서 연동하라는 마감 전선 연결 작업
                                .userService(customOAuth2UserService)
                        )
                        // 자동으로 오버라이드된 onAuthenticationSuccess가 호출되는 게 아니다. 등록해줘야 함
                        .successHandler(myLoginSuccessHandler)
                        // 🌟 [추가] 카카오 로그인 최종 성공 시 무조건 이동할 내 서비스 주소 지정!
                        // 우선 테스트용으로 웰컴 페이지나 특정 콘솔을 확인할 수 있는 주소를 적어줍니다.
                        // successHandler를 쓸거면, defaultSuccessUrl는 사용하면 안된다.
//                        .defaultSuccessUrl("/", true)
                )
                // 🌟 [추가] 시큐리티 순정 로그아웃 방화벽 라인 개통
                .logout(logout -> logout
                        .logoutUrl("/logout") // 프론트에서 이 주소로 POST 요청을 날리면 로그아웃 처리 가동됨
                        // 로그아웃 성공 시 카카오 계정 세션 파괴 페이지로 브라우저를 던져버림
                        .logoutSuccessHandler((request, response, authentication) -> {
                            System.out.println("### 우리 서버 세션 파괴 완료 -> 카카오 세션 파괴하러 이동");

                            final String KAKAO_CLIENT_ID = "35af34b67fcd8f09d8107740dee88b3b";
                            // 카카오가 세션 다 불태우고 최종 복귀할 우리 주소 (아래 컨트롤러에서 생성함)
                            final String LOGOUT_REDIRECT_URI = "http://localhost:8080/kakao/logout-callback";

                            // 카카오 공식 로그아웃 URL
                            String kakaoLogoutUrl = "https://kauth.kakao.com/oauth/logout"
                                    + "?client_id=" + KAKAO_CLIENT_ID
                                    + "&logout_redirect_uri=" + LOGOUT_REDIRECT_URI;

                            response.sendRedirect(kakaoLogoutUrl);
                        })
                        // 로그아웃 시 우리 브라우저에 남은 쿠키 자동 삭제 세팅
                        .addLogoutHandler(new CookieClearingLogoutHandler("user_name"))
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }
}
