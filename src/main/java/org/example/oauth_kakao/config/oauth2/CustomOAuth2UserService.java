package org.example.oauth_kakao.config.oauth2;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    // Q. 이 메서드가 호출된 시점에서, 이미 카카오 로그인에 성공한 건데 내 db에 관련해서 뭘 할 수 있다는 건지?
    // 오버라이드 메서드라 내 마음대로 반환 타입을 수정할 수 있는 것도 아닐텐데.
    //
    // A. 이 메서드는 프론트엔드에게 최종 응답(JSON)을 보내는 자리가 아닙니다.
    // 여기는 오직 카카오한테 털어온 유저 정보를 우리 회원 DB와 동기화(비교)하기 위한 '거쳐가는 정거장'일 뿐입니다.
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. 부모 메서드를 실행하는 순간, 스프링이 빽단에서 카카오와 토큰 교환하고 유저 정보까지 다 받아옵니다.
        // 현재 클래스의 loadUser()가 실행될 때는 액세스 토큰만 받아온 상태이다.
        // 부모의 loadUser() 내부에서 이 액세스 토큰을 이용해서 사용자 정보를 받아오는 것이다.
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // 2. 카카오가 넘겨준 유저 정보 JSON 덩어리를 Map으로 그대로 슥 꺼냅니다.
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // 3. 털어온 ID값 디버깅 확인 (아까 로그에 찍혔던 id=4910461181이 여기 찍힙니다.)
        Long kakaoId = (Long) attributes.get("id");
        System.out.println("카카오 로그인 성공 유저 ID: " + kakaoId);

        // 4. [여기서 서비스 사용!]
        // 여기서 내 회원 DB(MSSQL) 조회해서 가입시키거나, 우리 자체 JWT 구워주는 로직 실행하면 끝!
        // Map 덩어리(attributes)나 kakaoId를 내 서비스로 넘겨서 가입 및 우리 토큰 발급 로직 처리
        // myUserService.processKakaoLogin(attributes);

        // 예시
        // 💥 [실무 핵심 로직 구현]
        // 1. 내 MSSQL 회원 테이블에서 이 kakaoId를 가진 회원이 이미 있는지 Mapper로 찔러봅니다.
//        UserVO member = userMapper.findByKakaoId(kakaoId);
//
//        if (member == null) {
//            // 2. 만약 없다면? 카카오로 최초 로그인한 유저이므로,
//            //    카카오가 준 닉네임 등을 엮어서 회원 테이블에 INSERT(회원가입) 시켜버립니다.
//            userMapper.insertKakaoMember(kakaoId, attributes.get("nickname"));
//        } else {
//            // 3. 이미 존재하는 회원이라면? 그냥 로그인 절차이므로
//            //    최근 로그인 시간 같은 걸 UPDATE 쳐줍니다.
//            userMapper.updateLoginTime(kakaoId);
//        }

        return oAuth2User;
    }
}
