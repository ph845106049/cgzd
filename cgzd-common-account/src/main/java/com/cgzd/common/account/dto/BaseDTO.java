/**
 * FileName: BaseDTO
 * Author:   lichangtong
 * Date:     2022/3/31 14:32
 * Description: DTO 基类
 * History:
 */

package com.cgzd.common.account.dto;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author lichangtong
 * @Version v1.0
 * @ClassName
 * @Date 2022/3/31 14:32
 * @Description <请输入一句话描述该类功能>
 * @Copyright <成功之道>
 */
@Data
@ToString
public class BaseDTO implements Serializable {

    /**
     * 每页条数
     */
    @NotNull(message = "每页展示数量不能为空")
    private Integer pageSize = 10;
    /**
     * 当前页
     */
    @NotNull(message = "当前页不能为空")
    private Integer pageNum = 1;
}
