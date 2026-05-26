package cn.iocoder.yudao.module.demo.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.demo.dal.mysql.group.DemoGroupMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 1. 声明 Bean
@Component
public class DemoTestJob  implements JobHandler{

    // 依赖注入
    @Resource
    private DemoGroupMapper groupMapper;

    @Override
    // 声明 @TenantJob (opens new window)注解在 Job 类上，实现并行遍历每个租户，执行定时任务的逻辑。
    @TenantJob
    public String execute(String param) {

        // 2. 调用 Service 执行对应的业务逻辑
        System.out.println("---------------开始-----------------");
        System.out.println("执行时间：\t" + getLocalNowDateTime());
        System.out.println("任务执行的参数：\t" + param);
        Long count = groupMapper.selectCount();
        System.out.println("用户组数量：\t" + count);
        System.out.println("---------------结束-----------------");

        // 3. 返回执行结果的字符串，操作日志会尽量记录，方便排查问题
        return "用户组数量：" + count;
    }


    /**
     * 获取当前时间字符串
     * @return
     */
    public String getLocalNowDateTime() {
        // 1. 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 2. 定义你想要的时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 3. 格式化并输出
        String formatTime = now.format(formatter);
        return formatTime;
    }
}