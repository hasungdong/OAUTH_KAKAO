package org.example.oauth_kakao.test;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class KakaoLogoutController {

    @GetMapping("/kakao/logout-callback")
    public void logoutCallback(HttpServletResponse response) throws IOException {
        System.out.println("### 카카오 계정 로그아웃 최종 컴백 -> 메인 페이지로 복귀");
        // 마무리가 다 끝났으니 메인 index.html로 유저를 돌려보냅니다.
        response.sendRedirect("http://localhost:8080/");
    }
}
