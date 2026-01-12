package com.dbappsecurity.aas.module.resources.collect.account;

/**
 * 账号资源匹配缓存key
 *
 * @param appId   应用ID
 * @param account 账号值
 *
 * @author spike.wang
 * @ClassName AccountCacheKey.java
 * @createTime 2024/3/21 10:08:00
 */
record AccountCacheKey(long appId, String account) {

}
