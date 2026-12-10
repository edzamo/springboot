package com.ezamora.web.fruit;

public class FruitNotFoundException extends RuntimeException {
    public FruitNotFoundException(Long id) { super("No existe la fruta " + id); }
}
