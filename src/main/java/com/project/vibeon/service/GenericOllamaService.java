package com.project.vibeon.service;

public interface GenericOllamaService {
    <T> T generateContent(String prompt,Class<T>response);

}
