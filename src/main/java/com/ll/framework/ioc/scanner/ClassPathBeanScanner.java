package com.ll.framework.ioc.scanner;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import com.ll.framework.ioc.dto.BeanDefinitionDto;
import com.ll.standard.util.Ut;
import org.reflections.Reflections;

import java.lang.annotation.Annotation;
import java.lang.reflect.Modifier;
import java.util.*;


public final class ClassPathBeanScanner {

    // 어노테이션 스캔
    private static final Class<? extends Annotation>[] AnnoScan = new Class[]{
            Component.class, Service.class, Repository.class, Configuration.class
    };

    private final String[] basePackages;

    public ClassPathBeanScanner(String... basePackages) { // 외부에서 생성자 주입
        this.basePackages = (basePackages == null || basePackages.length == 0) ? new String[]{"com.ll"} : basePackages;
    }

    public Map<String, BeanDefinitionDto> scan() {
        Map<String, BeanDefinitionDto> out = new LinkedHashMap<>(); // 이름 -> 정의로 순서 보존

        for (String base : basePackages) {
            Reflections reflections = new Reflections(base);

            // 스캔 대상 어노테이션들 구상클래스만 남기기
            Set<Class<?>> candidateTypes = new LinkedHashSet<>();

            for (Class<? extends Annotation> ann : AnnoScan) {
                Set<Class<?>> found = reflections.getTypesAnnotatedWith(ann, true);
                for (Class<?> type : found) {
                    if (isConcrete(type)) {
                        candidateTypes.add(type);
                    }
                }
            }

            for (Class<?> type : candidateTypes) {
                String name = Ut.str.lcfirst(type.getSimpleName());
                BeanDefinitionDto exist = out.putIfAbsent(name, BeanDefinitionDto.of(name, type)); // 이름 충돌없이 맵 등록
                if (exist != null && !exist.getType().equals(type)) {
                    // 이름 같을시에 예외처리
                    throw new IllegalStateException("빈 이름 충돌: '" + name + "'");
                }
            }
        }
        return out;
    }

    // 구상 클래스인지 검사하는 필터
    private static boolean isConcrete(Class<?> c) {
        int m = c.getModifiers();
        // 인터페이스,어노테이션,enum,추상클래스 제외
        return !c.isInterface() && !c.isAnnotation() && !c.isEnum() && !Modifier.isAbstract(m);
    }
}
