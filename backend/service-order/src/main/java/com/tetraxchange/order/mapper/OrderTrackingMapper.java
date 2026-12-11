package com.tetraxchange.order.mapper;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.time.LocalDateTime;
@Mapper
public interface OrderTrackingMapper {
    record Event(String status, LocalDateTime recordedAt) {}
    @Insert("INSERT INTO order_tracking_event(order_id,status) VALUES(#{id},#{status})")
    int record(@Param("id") Long id,@Param("status") String status);
    @Select("SELECT status, recorded_at FROM order_tracking_event WHERE order_id=#{id} ORDER BY id")
    @ConstructorArgs({@Arg(column="status",javaType=String.class),@Arg(column="recorded_at",javaType=LocalDateTime.class)})
    List<Event> history(@Param("id") Long id);
}
