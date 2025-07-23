package com.future.allUtils.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum OptionOrder {
    A(1,"A"),
    B(2,"B"),
    C(3,"C"),
    D(4,"D"),
    E(5,"E"),
    F(6,"F"),
    G(7,"G"),
    H(8,"H"),
    I(9,"I"),
    J(10,"J"),
    K(11,"K"),
    L(12,"L"),
    M(13,"M"),
    N(14,"N"),
    O(15,"O"),
    P(16,"P"),
    Q(17,"Q");
    @EnumValue
    private final int value;
    @JsonValue
    private final String description;

}
