package com.omidmohebbise.sp.ai.springaiexamples.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Animal(String commonName, String scientificName, String habitat) {}


