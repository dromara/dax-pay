package cn.daxpay.open.payment.trade.order.handler;

import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.postgresql.util.PGobject;
import tools.jackson.core.type.TypeReference;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/// # 订单商品明细 jsonb 类型处理器
///
/// 用于 `pay_normal_order.goods_detail` / `pay_gateway_order.goods_detail`(List<[GoodsDetail]>):
/// PostgreSQL 不会把 varchar 参数隐式转 jsonb, MyBatis-Plus 自带的 `JacksonTypeHandler`
/// 走 `setString` 会报 `column "goods_detail" is of type jsonb but expression is of type character varying`;
/// 这里用 [PGobject] 显式声明 jsonb, 读取用 [TypeReference] 保留列表元素类型。
public class GoodsDetailJsonbTypeHandler extends BaseTypeHandler<List<GoodsDetail>> {

    private static final TypeReference<List<GoodsDetail>> TYPE = new TypeReference<>() {};

    /// 将商品明细列表序列化后按 PostgreSQL jsonb 类型写入数据库。
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<GoodsDetail> parameter, JdbcType jdbcType)
            throws SQLException {
        PGobject jsonb = new PGobject();
        jsonb.setType("jsonb");
        jsonb.setValue(JacksonUtil.toJson(parameter));
        ps.setObject(i, jsonb);
    }

    @Override
    public List<GoodsDetail> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public List<GoodsDetail> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public List<GoodsDetail> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    /// jsonb 原文 → 商品明细列表(空串按无明细处理)
    private List<GoodsDetail> parse(String json) {
        return json == null || json.isBlank() ? null : JacksonUtil.toBean(json, TYPE);
    }
}
