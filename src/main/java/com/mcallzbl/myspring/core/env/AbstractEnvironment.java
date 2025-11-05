package com.mcallzbl.myspring.core.env;

import java.util.*;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 * 提供Environment的基本实现
 */
public abstract class AbstractEnvironment implements ConfigurableEnvironment {
    /**
     * 活跃的profiles属性名
     */
    public static final String ACTIVE_PROFILES_PROPERTY_NAME = "spring.profiles.active";

    /**
     * 默认的profiles属性名
     */
    public static final String DEFAULT_PROFILES_PROPERTY_NAME = "spring.profiles.default";
    /**
     * 默认的profile名
     */
    protected static final String DEFAULT_PROFILE_NAME = "default";

    /**
     * 属性源集合
     */
    private final MutablePropertySources propertySources = new MutablePropertySources();

    /**
     * 活跃的profiles
     */
    private final Set<String> activeProfiles = new LinkedHashSet<>();

    /**
     * 默认的profiles
     */
    private final Set<String> defaultProfiles = new LinkedHashSet<>(Collections.singleton(DEFAULT_PROFILE_NAME));


    public AbstractEnvironment() {
        customizePropertySources(propertySources);

        String[] activeProfiles = getProfilesFromProperty(ACTIVE_PROFILES_PROPERTY_NAME);
        if (activeProfiles != null) {
            setActiveProfiles(activeProfiles);
        }

        String[] defaultProfiles = getProfilesFromProperty(DEFAULT_PROFILES_PROPERTY_NAME);
        if (defaultProfiles != null) {
            setDefaultProfiles(defaultProfiles);
        }

    }


    /**
     * 自定义属性源
     * 子类可以重写此方法添加自定义属性源
     *
     * @param propertySources 属性源集合
     */
    protected void customizePropertySources(MutablePropertySources propertySources) {

    }

    /**
     * 从属性中获取profiles
     *
     * @param propertyName 属性名
     * @return profiles数组，如果不存在返回null
     */
    private String[] getProfilesFromProperty(String propertyName) {
        String profilesStr = getProperty(propertyName);
        if (profilesStr != null && !profilesStr.isEmpty()) {
            return profilesStr.split(",");
        }
        return null;
    }

    /**
     * 设置活跃的profiles
     *
     * @param profiles 活跃的profiles数组
     */
    @Override
    public void setActiveProfiles(String... profiles) {
        if (profiles == null || profiles.length == 0) {
            activeProfiles.clear();
            return;
        }

        for (String profile : profiles) {
            validateProfile(profile);
        }

        activeProfiles.clear();
        Collections.addAll(activeProfiles, profiles);
    }

    /**
     * 添加活跃的profile
     *
     * @param profile 活跃的profile
     */
    @Override
    public void addActiveProfile(String profile) {
        validateProfile(profile);
        activeProfiles.add(profile);
    }

    /**
     * 设置默认的profiles
     *
     * @param profiles 默认的profiles数组
     */
    public void setDefaultProfiles(String... profiles) {
        if (profiles == null || profiles.length == 0) {
            defaultProfiles.clear();
            return;
        }

        for(String profile : profiles) {
            validateProfile(profile);
        }

        defaultProfiles.clear();
        Collections.addAll(this.defaultProfiles, profiles);
    }

    /**
     * 获取活跃的profiles
     *
     * @return 活跃的profiles数组
     */
    @Override
    public String[] getActiveProfiles() {
        return activeProfiles.toArray(new String[0]);
    }

    /**
     * 获取默认的profiles
     *
     * @return 默认的profiles数组
     */
    @Override
    public String[] getDefaultProfiles() {
        return this.defaultProfiles.toArray(new String[0]);
    }

    /**
     * 判断指定的profile是否激活
     *
     * @param profile profile名称
     * @return 如果激活返回true，否则返回false
     */
    @Override
    public boolean acceptsProfiles(String profile) {
        validateProfile(profile);

        // 如果活跃的profiles为空，则使用默认的profiles
        if (this.activeProfiles.isEmpty()) {
            return this.defaultProfiles.contains(profile);
        }

        return this.activeProfiles.contains(profile);
    }

    /**
     * 判断指定的profiles中是否有任一激活
     *
     * @param profiles profile名称数组
     * @return 如果有任一激活返回true，否则返回false
     */
    @Override
    public boolean acceptsProfiles(String... profiles) {
        if (profiles == null) {
            return false;
        }

        for (String profile : profiles) {
            if (acceptsProfiles(profile)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 验证profile名称
     *
     * @param profile profile名称
     * @throws IllegalArgumentException 如果profile名称不合法
     */
    private void validateProfile(String profile) {
        if (profile == null || profile.isEmpty()) {
            throw new IllegalArgumentException("Profile不能为空");
        }
    }

    /**
     * 获取系统属性
     *
     * @return 系统属性
     */
    @Override
    public Map<String, Object> getSystemProperties() {
        try {
            Properties props = System.getProperties();
            Map<String, Object> res = new LinkedHashMap<>(props.size());

            for(Map.Entry<Object, Object> entry : props.entrySet()) {
                res.put(entry.getKey().toString(), entry.getValue());
            }
            return Collections.unmodifiableMap(res);
        } catch (SecurityException ex) {
            return Collections.emptyMap();
        }
    }

    /**
     * 获取系统环境变量
     *
     * @return 系统环境变量
     */
    public Map<String, Object> getSystemEnvironment() {
        try {
            return new HashMap<>(System.getenv());
        } catch (Exception ex) {
            return Collections.emptyMap();
        }
    }

    /**
     * 获取属性源集合
     *
     * @return 属性源集合
     */
    @Override
    public MutablePropertySources getPropertySources() {
        return this.propertySources;
    }

    /**
     * 合并另一个Environment的配置
     *
     * @param parent 父Environment
     */
    @Override
    public void merge(ConfigurableEnvironment parent) {
        if (parent == null) {
            return;
        }
        // 合并属性源
        for (PropertySource<?> propertySource : parent.getPropertySources()) {
            if (!this.propertySources.contains(propertySource.getName())) {
                this.propertySources.addLast(propertySource);
            }
        }

        // 合并活跃的profiles
        String[] parentActiveProfiles = parent.getActiveProfiles();
        if (parentActiveProfiles.length > 0) {
            this.activeProfiles.addAll(Arrays.asList(parentActiveProfiles));
        }
        // 合并默认的profiles
        Set<String> parentDefaultProfiles = new LinkedHashSet<>(Arrays.asList(parent.getDefaultProfiles()));
        if (!parentDefaultProfiles.isEmpty() && !parentDefaultProfiles.contains(DEFAULT_PROFILE_NAME)) {
            defaultProfiles.addAll(parentDefaultProfiles);
        }
    }

    /**
     * 获取指定名称的属性值
     *
     * @param key 属性名称
     * @return 属性值，如果不存在返回null
     */
    @Override
    public String getProperty(String key) {
        for (PropertySource<?> propertySource : this.propertySources) {
            Object value = propertySource.getProperty(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

    /**
     * 获取指定名称的属性值，如果不存在则使用默认值
     *
     * @param key 属性名称
     * @param defaultValue 默认值
     * @return 属性值，如果不存在返回默认值
     */
    @Override
    public String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value != null ? value : defaultValue;
    }

    /**
     * 获取指定名称的属性值，并转换为指定类型
     *
     * @param key 属性名称
     * @param targetType 目标类型
     * @param <T> 目标类型泛型
     * @return 属性值，如果不存在返回null
     */
    @Override
    public <T> T getProperty(String key, Class<T> targetType) {
        String value = getProperty(key);
        if (value == null) {
            return null;
        }
        return convertValueToTargetType(value, targetType);
    }

    /**
     * 获取指定名称的属性值，并转换为指定类型，如果不存在则使用默认值
     *
     * @param key 属性名称
     * @param targetType 目标类型
     * @param defaultValue 默认值
     * @param <T> 目标类型泛型
     * @return 属性值，如果不存在返回默认值
     */
    @Override
    public <T> T getProperty(String key, Class<T> targetType, T defaultValue) {
        T value = getProperty(key, targetType);
        return value != null ? value : defaultValue;
    }

    /**
     * 判断指定名称的属性是否存在
     *
     * @param key 属性名称
     * @return 如果存在返回true，否则返回false
     */
    @Override
    public boolean containsProperty(String key) {
        for (PropertySource<?> propertySource : this.propertySources) {
            if (propertySource.containsProperty(key)) {
                return true;
            }
        }
        return false;
    }



    /**
     * 将字符串值转换为目标类型
     *
     * @param value 字符串值
     * @param targetType 目标类型
     * @param <T> 目标类型泛型
     * @return 转换后的值
     */
    private <T> T convertValueToTargetType(String value, Class<T> targetType) {
        Object result = switch (targetType.getSimpleName()) {
            case "String" -> value;
            case "Integer", "int" -> Integer.valueOf(value);
            case "Long", "long" -> Long.valueOf(value);
            case "Double", "double" -> Double.valueOf(value);
            case "Float", "float" -> Float.valueOf(value);
            case "Boolean", "boolean" -> Boolean.valueOf(value);
            case "Short", "short" -> Short.valueOf(value);
            case "Byte", "byte" -> Byte.valueOf(value);
            case "Character", "char" -> {
                if (value.length() != 1) {
                    throw new IllegalArgumentException("char类型长度必须为1: " + value);
                }
                yield value.charAt(0);
            }
            default -> throw new IllegalArgumentException("不支持的目标类型: " + targetType.getName());
        };

        return targetType.cast(result);
    }

    /**
     * 重写toString方法
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " {activeProfiles=" + this.activeProfiles +
                ", defaultProfiles=" + this.defaultProfiles +
                ", propertySources=" + this.propertySources + "}";
    }

}
