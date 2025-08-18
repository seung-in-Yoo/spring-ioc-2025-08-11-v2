package com.ll.framework.ioc.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

// Bean 이름,타입 관련 Dto
@Getter
@EqualsAndHashCode(of = {"name", "type"}) // name, type으로 값 동등성 비교
@ToString(onlyExplicitlyIncluded = true)
public final class BeanDefinitionDto {
    private final String name;
    private final Class<?> type; // 모든 클래스 가능하도록 설정

    private BeanDefinitionDto(String name, Class<?> type) {
        this.name = name;
        this.type = type;
    }

    // 정적 팩토리 메서드 정의
    public static BeanDefinitionDto of(String name, Class<?> type) {
        String trimmed = java.util.Objects.requireNonNull(name, "name").trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("DTO 이름은 빈칸일 수 없습니다.");
        }
        return new BeanDefinitionDto(trimmed, java.util.Objects.requireNonNull(type, "type"));
    }

    @ToString.Include(name = "이름")
    String includeName() { return name; }

    @ToString.Include(name = "타입")
    String includeType() { return type.getName(); }
}