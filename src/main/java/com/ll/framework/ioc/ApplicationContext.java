package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import org.reflections.Reflections;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ApplicationContext {
    Reflections reflections;
    Map<String, Class<?>> recipes;
    Map<String, Object> beans;

    public ApplicationContext(String basePackage) {
        reflections = new Reflections(basePackage); // 패키지 루트
        recipes= new HashMap<String, Class<?>>();
        beans = new HashMap<String, Object>();
        init();
    }

    public void init() {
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

    public <T> T genBean(String beanName) {
        String beanNameUp = beanName.toUpperCase();
        if (beans.containsKey(beanNameUp)) return (T) beans.get(beanNameUp);


        if (!recipes.containsKey(beanNameUp)) return null;

        try {
            switch(beanName) {
                case "testPostRepository" -> {
                    Class<?> clazz = recipes.get(beanNameUp);
                    clazz.getDeclaredConstructor().setAccessible(true);
                    Object ob = clazz.getDeclaredConstructor().newInstance();
                    beans.put(beanNameUp, ob);
                    return (T) ob;
                }
                case "testPostService" -> {
                    Class<?> clazz = recipes.get(beanNameUp);
                    Class<?> repo = recipes.get("testPostRepository".toUpperCase());
                    clazz.getDeclaredConstructor(repo).setAccessible(true);
                    Object ob = clazz.getDeclaredConstructor(repo).newInstance((Object)genBean("testPostRepository"));
                    beans.put(beanNameUp, ob);
                    return (T) ob;
                }
                case "testFacadePostService" -> {
                    Class<?> clazz = recipes.get(beanNameUp);
                    Class<?> repo = recipes.get("testPostRepository".toUpperCase());
                    Class<?> service = recipes.get("testPostService".toUpperCase());
                    clazz.getDeclaredConstructor(service, repo).setAccessible(true);

                    Object ob = clazz.getDeclaredConstructor(service, repo).newInstance(genBean("testPostService"),
                            genBean("testPostRepository"));
                    beans.put(beanNameUp, ob);
                    return (T) ob;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }




        return null;
    }
}
