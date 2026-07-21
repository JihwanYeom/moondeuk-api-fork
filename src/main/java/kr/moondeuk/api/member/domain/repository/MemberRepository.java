package kr.moondeuk.api.member.domain.repository;

import kr.moondeuk.api.member.domain.LoginProvider;
import kr.moondeuk.api.member.domain.Member;

import java.util.Optional;

public interface MemberRepository {

    Optional<Member> findByProviderAndExternalSubject(LoginProvider provider, String externalSubject);

    Member save(Member member);
}
