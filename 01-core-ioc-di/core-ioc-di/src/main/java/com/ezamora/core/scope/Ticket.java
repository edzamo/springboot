package com.ezamora.core.scope;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/** prototype: una instancia NUEVA cada vez que se pide. (El valor por defecto es singleton: una sola.) */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Ticket { }
