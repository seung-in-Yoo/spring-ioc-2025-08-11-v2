package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import com.ll.standard.util.Ut;
import org.reflections.Reflections;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

public class ApplicationContext {
    private final Map <String, Object> beans;
    private final Map <String, Class<?>> beanClasses;
    String basePackage;
    Reflections reflections;

    public ApplicationContext(String basePackage) {
        this.basePackage = basePackage;
        beans = new HashMap<>();
        reflections = new Reflections(basePackage);
        beanClasses = new HashMap<>();
    }

    public void init() {
        for (Class<?> c : reflections.getTypesAnnotatedWith(Component.class)) {
            String temp = Ut.str.lcfirst(c.getSimpleName());
            beanClasses.put(temp, c);
        }
        for (Class<?> c : reflections.getTypesAnnotatedWith(Repository.class)) {
            String temp = Ut.str.lcfirst(c.getSimpleName());
            beanClasses.put(temp, c);
        }
        for (Class<?> c : reflections.getTypesAnnotatedWith(Service.class)) {
            String temp = Ut.str.lcfirst(c.getSimpleName());
            beanClasses.put(temp, c);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T genBean(String beanName) {
        if(beans.containsKey(beanName)) return (T) beans.get(beanName);
        if(!beanClasses.containsKey(beanName)) return null;

        Class<?> c = beanClasses.get(beanName);

        try {
            Constructor<?> constructor = c.getDeclaredConstructors()[0];
            constructor.setAccessible(true);

            Object[] args = new Object[constructor.getParameterTypes().length];
            for (int i = 0; i < args.length; i++) {
                String name = Ut.str.lcfirst(constructor.getParameterTypes()[i].getSimpleName());
                args[i] = genBean(name);
            }
            Object bean = constructor.newInstance(args);
            beans.put(beanName, bean);
            return (T) bean;
        } catch (Exception e) {
            System.err.println("bean 생성중 에러 발생: "+beanName);
            e.printStackTrace();
            return null;
        }
    }
}
