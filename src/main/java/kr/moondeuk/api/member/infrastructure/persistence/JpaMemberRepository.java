package kr.moondeuk.api.member.infrastructure.persistence;

import kr.moondeuk.api.member.domain.LoginProvider;
import kr.moondeuk.api.member.domain.Member;
import kr.moondeuk.api.member.domain.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaMemberRepository implements MemberRepository {

    private final MemberJpaRepository memberJpaRepository;

    @Override
    public Optional<Member> findByProviderAndExternalSubject(LoginProvider provider, String externalSubject) {
        return memberJpaRepository.findByProviderAndExternalSubject(provider, externalSubject);
    }

    @Override
    public Member save(Member member) {
        return memberJpaRepository.save(member);
    }
}
