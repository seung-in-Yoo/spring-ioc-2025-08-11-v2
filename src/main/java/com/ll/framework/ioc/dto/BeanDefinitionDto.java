package com.ll.framework.ioc.dto;

import java.util.Objects;

// Bean 이름,타입 관련 Dto
public final class BeanDefinitionDto {
    private final String name;
    private final Class<?> type; // 모든 클래스 가능하도록 설정

    private BeanDefinitionDto(String name, Class<?> type) {
        this.name = name;
        this.type = type;
    }

    // 정적 팩토리 메서드 정의
    public static BeanDefinitionDto of(String name, Class<?> type) {
        String trimmed = Objects.requireNonNull(name, "name").trim(); // 공백제거
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("DTO 이름은 빈칸일 수 없습니다.");
        }
        return new BeanDefinitionDto(trimmed, Objects.requireNonNull(type, "type"));
    }

    public String getName() {
        return name;
    }

    public Class<?> getType() {
        return type;
    }

    @Override
    public String toString() {
        return "BeanDefinitionDto{이름='" + name + "', 타입=" + type.getName() + "}"; // 디버깅용
    }

    @Override
    public boolean equals(Object obj) {
        // 동등성 비교 (확장용)
        if (this == obj) { return true; }
        if (!(obj instanceof BeanDefinitionDto)) { return false; }
        BeanDefinitionDto that = (BeanDefinitionDto) obj;
        return name.equals(that.name) && type.equals(that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type); // 중복 정의 감지용 (값 기반 동일성 보장)
    }
}
