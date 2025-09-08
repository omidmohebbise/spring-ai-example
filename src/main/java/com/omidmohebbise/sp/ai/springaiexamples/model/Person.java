package com.omidmohebbise.sp.ai.springaiexamples.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Person(String name, Integer age, String country) {}
