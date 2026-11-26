package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Mtz
 * @version 1.0
 * @2023/10/2010:11
 * @function
 * @comment
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestBook {

    private Integer id;
    private String BookName;
    private Integer quantity;
}
