package org.example.oauth_kakao.test;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping(value = "/")
public class TestController {

    @GetMapping(value = "home")
    public String home() {
        return "home";
    }
}
