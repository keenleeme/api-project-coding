package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.IUserAuthAssetQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 *
 * 应用资源 业务bean对象
 *
 * @author stream.shen

 * @createTime 2022/06/24 16:42:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ResAppBO extends ResApp implements IUserAuthAssetQuery {

}
