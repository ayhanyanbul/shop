package com.shopcore.common.api;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Import;

/** Servisler bu modulu bagimlilik olarak eklediginde handler otomatik devreye girer. */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import({GlobalExceptionHandler.class, Messages.class, ApiResponseMessageAdvice.class})
public class CommonApiAutoConfiguration {
}
