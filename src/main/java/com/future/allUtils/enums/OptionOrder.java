package com.future.allUtils.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum OptionOrder {

    A(0,"A"),
    B(1,"B"),
    C(2,"C"),
    D(3,"D"),
    E(4,"E"),
    F(5,"F"),
    G(6,"G"),
    H(7,"H"),
    I(8,"I"),
    J(9,"J"),
    K(10,"K"),
    L(11,"L"),
    M(12,"M"),
    N(13,"N"),
    O(14,"O"),
    P(15,"P"),
    Q(16,"Q");
    @EnumValue
    private final int value;
    @JsonValue
    private final String description;

}
