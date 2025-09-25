package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;//继承BaseMapper
import org.apache.ibatis.annotations.Mapper;
import org.example.bean.ChatRecord;
@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {

}
