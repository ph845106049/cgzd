
import java.util.ArrayList;
import java.util.Collection;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherExcelImportParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherUpdateParam;
import com.google.common.collect.Lists;
import java.util.Date;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;import com.cgzd.common.account.dto.kts.backend.user.teacher.TeacherAddParam;
import org.junit.Test;

import static cn.hutool.json.JSONUtil.toJsonStr;
import static java.lang.System.out;

/**
 * @author wangnan
 * @create 2022/3/12
 */
public class TeacherTest {

    @Test
    public void testCreateAddParam(){
        TeacherAddParam param = new TeacherAddParam();
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(0);
        schoolDto.setClasses(0);
        schoolDto.setGrades(0);

        param.setRealName("");
        param.setGender(0);
        param.setPhone("");
        param.setIdCard("");
        param.setBirthday(new Date());
        param.setOfficeGradeClass(schoolDto);
        param.setRegionCodes(Lists.newArrayList());
        param.setAvatar("");
        param.setIdentity("");
        out.println(toJsonStr(param));
    }

    @Test
    public void testCreateUpdateParam(){
        TeacherUpdateParam param = new TeacherUpdateParam();
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(0);
        schoolDto.setClasses(0);
        schoolDto.setGrades(0);
        param.setUuid(1);
        param.setRealName("");
        param.setGender(0);
        param.setPhone("");
        param.setIdCard("");
        param.setBirthday(new Date());
        param.setOfficeGradeClass(schoolDto);
        param.setRegionCodes(Lists.newArrayList());
        param.setAvatar("");
        out.println(toJsonStr(param));
    }
    @Test
    public void testCreateSearchParam(){
        TeacherSearchParam param = new TeacherSearchParam();
        param.setUuids(new ArrayList<>());
        param.setRegionList(Lists.newArrayList());
        param.setKeyword("");
        param.setSchools(0);
        param.setGrades(0);
        param.setClasses(0);
        param.setPageNum(0);
        param.setPageSize(0);
        out.println(toJsonStr(param));
    }
    @Test
    public void testCreateImportParam(){
        TeacherExcelImportParam param = new TeacherExcelImportParam();
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(0);
        schoolDto.setClasses(0);
        schoolDto.setGrades(0);
        param.setRealName("");
        param.setGender("");
        param.setPhone("");
        param.setIdCard("");
        param.setBirthday("");
        param.setIdentity("");
        param.setOfficeGradeClass(schoolDto);
        param.setRegion(new ArrayList<>());


        out.println(toJsonStr(param));
    }
}
