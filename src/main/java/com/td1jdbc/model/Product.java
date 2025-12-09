package com.td1jdbc.model;


import lombok.*;
import java.time.Instant;
import java.util.List;

@Getter
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class Product {
    private int id;
    private String name;
    private double price;
    private Instant creationDateTime;
    private List<String> categoryNames;
}
