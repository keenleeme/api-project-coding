package com.dbappsecurity.aas.module.resources.collect.url;

/**
 * URL缓存key对象
 *
 * @param url        URL路径
 * @param httpMethod HTTP方法
 * @param appId      应用ID
 *
 * @author spike.wang
 * @ClassName UrlCacheKey.java
 * @createTime 2024/2/19 19:58:00
 */
record UrlCacheKey(
    String url,
    String httpMethod,
    String appId
) {

}
