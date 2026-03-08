package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationRetryTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("status", 2).lt("retry_count", 5);
        List<TongzhijiluEntity> failedRecords = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity record : failedRecords) {
            try {
                JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(record.getJiuzhentongzhiId());
                if (notification != null) {
                    boolean success = sendNotification(notification);
                    record.setLastRetryTime(new Date());
                    record.setRetryCount(record.getRetryCount() + 1);
                    
                    if (success) {
                        record.setStatus(1);
                        record.setErrorMessage(null);
                        notification.setTongzhizhuangtai(1);
                    } else {
                        if (record.getRetryCount() >= 5) {
                            record.setStatus(3);
                            record.setErrorMessage("已达到最大重试次数");
                        }
                    }
                    
                    tongzhijiluService.updateById(record);
                    jiuzhentongzhiService.updateById(notification);
                }
            } catch (Exception e) {
                record.setLastRetryTime(new Date());
                record.setRetryCount(record.getRetryCount() + 1);
                if (record.getRetryCount() >= 5) {
                    record.setStatus(3);
                    record.setErrorMessage("已达到最大重试次数，错误：" + e.getMessage());
                } else {
                    record.setErrorMessage("重试失败：" + e.getMessage());
                }
                tongzhijiluService.updateById(record);
            }
        }
    }

    private boolean sendNotification(JiuzhentongzhiEntity notification) {
        System.out.println("重试发送通知到: " + notification.getShouji() + ", 内容: " + notification.getTongzhibeizhu());
        return true;
    }
}
