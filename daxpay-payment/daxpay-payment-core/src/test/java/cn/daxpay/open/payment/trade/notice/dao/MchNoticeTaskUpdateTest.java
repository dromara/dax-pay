package cn.daxpay.open.payment.trade.notice.dao;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MchNoticeTaskUpdateTest {

    @Test
    void successfulRetryCanClearErrorAndSchedule() {
        var assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "notice");
        assistant.setCurrentNamespace("notice");
        var table = TableInfoHelper.initTableInfo(assistant, MchNoticeTask.class);
        for (String property : new String[]{"errorMsg", "nextTime"}) {
            var field = table.getFieldList().stream()
                    .filter(item -> property.equals(item.getProperty())).findFirst().orElseThrow();
            String sql = field.getSqlSet("et.");
            assertTrue(sql.contains("et." + property), sql);
            assertFalse(sql.contains("<if"), sql);
        }
    }
}
