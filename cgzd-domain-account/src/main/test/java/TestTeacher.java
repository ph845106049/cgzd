
import com.google.common.collect.Lists;
import java.util.Collection;import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import org.junit.Test;

import static java.lang.System.out;

/**
 * @author wangnan
 * @create 2022/3/16
 */
public class TestTeacher {

    @Test
    public void testTeacherSearchParam(){
        TeacherSearchParam searchParam = new TeacherSearchParam();
        searchParam.setRegionList(Lists.newArrayList());
        searchParam.setKeyword("");
        searchParam.setSchools(0);
        searchParam.setGrades(0);
        searchParam.setClasses(0);
        searchParam.setPageNum(0);
        searchParam.setPageSize(0);
         out.println(JSONUtil.toJsonStr(searchParam));
    }
}
