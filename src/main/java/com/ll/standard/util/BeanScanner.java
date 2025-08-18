package com.ll.standard.util;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import lombok.Getter;
import org.reflections.Reflections;

import java.lang.reflect.Field;
import java.util.*;

public class BeanScanner {
    Reflections reflections;
    @Getter
    Map<String, Class<?>> recipes;
    @Getter
    Map<String, Object> beans;

    public BeanScanner(String basePackage) {
        reflections = new Reflections(basePackage); // 패키지 루트
        recipes= new HashMap<String, Class<?>>();
        beans = new HashMap<String, Object>();

        Set<Class<?>> repos = reflections.getTypesAnnotatedWith(Repository.class);
        Set<Class<?>> services = reflections.getTypesAnnotatedWith(Service.class);
        Set<Class<?>> confs = reflections.getTypesAnnotatedWith(Configuration.class);
        Set<Class<?>> comps = reflections.getTypesAnnotatedWith(Component.class);
        addRecipe(repos, recipes);
        addRecipe(services, recipes);
        addRecipe(confs, recipes);
        addRecipe(comps, recipes);
    }

    public void addRecipe(Set<Class<?>> classes, Map<String, Class<?>> recipe) {
        for (Class<?> clazz : classes) {
            recipe.put(clazz.getSimpleName().toUpperCase(), clazz);
        }
    }

    public List<String> getFieldNameList(Class<?> clazz) throws Exception {
        List<String> classList = new ArrayList<>(){};
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            if (!recipes.containsKey(field.getName().toUpperCase())) throw new Exception("빈이 아닌 필드를 선언하였습니다.");
            classList.add(field.getName().toUpperCase());
        }

        return classList;
    }

    public List<Class<?>> getFieldClassList(List<String> fieldNameList) throws Exception {
        List<Class<?>> classList = new ArrayList<>(){};
        for (String name : fieldNameList) {
            if (!recipes.containsKey(name.toUpperCase())) throw new Exception("빈이 아닌 필드를 선언하였습니다.");
            classList.add(recipes.get(name.toUpperCase()));
        }

        return classList;
    }

    public Object genBean(String beanName) throws Exception {
        beanName = beanName.toUpperCase();

        if (beans.containsKey(beanName)) return beans.get(beanName);
        if (!recipes.containsKey(beanName)) return null;

        Class<?> clazz = recipes.get(beanName);


        List<String> fieldNameList = getFieldNameList(clazz);
        List<Class<?>> fieldClasses = getFieldClassList(fieldNameList);
        Class<?>[] fieldClassArray = fieldClasses.toArray(Class<?>[]::new);

        Object[] obs = fieldNameList.stream().
                map(name -> {
                    try {
                        return genBean(name);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }).toArray();

        clazz.getDeclaredConstructor(fieldClassArray).setAccessible(true);
        Object ob = clazz.getDeclaredConstructor(fieldClassArray).newInstance(obs);
        beans.put(beanName, ob);
        return ob;
    }
}
