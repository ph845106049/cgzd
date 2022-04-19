package com.cgzd.common.account.enums.SysProjectComment;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Classname CommentTagEnum
 * @Author zzj
 * @Description 评价标签
 * @Date 2021/12/30 11:34
 */
@AllArgsConstructor
@Getter
public enum CommentTagEnum {

    TAG_ID_1(1,"干货满满"),
    TAG_ID_2(2,"高性价比"),
    TAG_ID_3(3,"讲师专业"),
    TAG_ID_4(4,"深入浅出"),
    TAG_ID_5(5,"内容优质"),
    TAG_ID_6(6,"值了值了"),
    TAG_ID_7(7,"讲解清晰"),
    TAG_ID_8(8,"获益匪浅"),
    ;

    private Integer id;
    private String  name;

    /**
     * 给的id 返回list
     * @param ids
     * @return
     */
    public static List<String> getNameByIds(List<String> ids){
        List<String> names = new ArrayList<>();

        if(ids.size() == 0)
        {
            return names;
        }

        for(CommentTagEnum item : values())
        {
            if(ids.contains(String.valueOf(item.getId())))
            {
                names.add(item.getName());
            }
        }

        return names;
    }

    /**
     * 校验给定的ids 是否属于枚举
     * @param ids
     * @return
     */
    public static Boolean checkIdExists(List<String> ids)
    {
        if( ids.size() == 0)
        {
            return false;
        }

        List<String> stringList = new ArrayList<>();

        for(CommentTagEnum item : values())
        {
            stringList.add(String.valueOf(item.getId()));
        }



        for(String id : ids){
            if (!stringList.contains(id)) {
                return false;
            }
        }

        return true;
    }

    public static String getNameLabel(List<String> ids){

        return getNameByIds(ids).stream().collect(Collectors.joining(","));
    }
}
