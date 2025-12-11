package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.ConversionService;
import com.mcallzbl.springlite.core.convert.converter.ConverterRegistry;
import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public class DefaultConversionService extends GenericConversionService {
    private static volatile @Nullable DefaultConversionService sharedInstance;

    public DefaultConversionService() {
        addDefaultConverters(this);
    }

    public static ConversionService getSharedInstance() {
        DefaultConversionService cs = sharedInstance;
        if (cs == null) {
            synchronized (DefaultConversionService.class) {
                cs = sharedInstance;
                if (cs == null) {
                    cs = new DefaultConversionService();
                    sharedInstance = cs;
                }
            }
        }
        return cs;
    }

    public static void addDefaultConverters(ConverterRegistry converterRegistry) {
        // TODO 暂时支持字符串转布尔值或者数字
        converterRegistry.addConverter(new StringToBooleanConverter());
        converterRegistry.addConverterFactory(new StringToNumberConverterFactory());
    }
}
