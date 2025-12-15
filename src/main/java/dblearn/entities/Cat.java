package dblearn.entities;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class Cat {
    private int id;
    private String name;
    private int age;
    private String color;
}