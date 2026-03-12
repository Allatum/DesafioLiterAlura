package com.desafioalura.LiterAlura.servicio;

public interface IDataConvertion {
    <T> T convertData(String json, Class<T> clase);
}
