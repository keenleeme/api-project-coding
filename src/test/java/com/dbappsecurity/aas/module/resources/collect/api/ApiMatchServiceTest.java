package com.dbappsecurity.aas.module.resources.collect.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.dbappsecurity.aas.config.ApiCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author spike.wang
 * @ClassName ApiMatchServiceTest.java
 * @createTime 2024/3/14 0:34:00
 */
class ApiMatchServiceTest {


  private static ApiMatchService apiMatchService;

  // @BeforeAll
  static void setUp() {
    AppConfig appConfig = new AppConfig();
    appConfig.setApiCollecting(new ApiCollectingConfig());
    apiMatchService = new ApiMatchService(null);

    List<ResApi> apiList = new ArrayList<>();

    apiList.add(new ResApi()
        .setApiId("1001")
        .setAppId("2001")
        .setApiMethod("GET")
        .setApiPathSegments(Map.of(
            "0", "user",
            "1", "list",
            "2", "all"
        )));

    apiList.add(new ResApi()
        .setApiId("1002")
        .setAppId("2001")
        .setApiMethod("GET")
        .setApiPathSegments(Map.of(
            "0", "user",
            "1", "list"
        )));
    apiList.add(new ResApi()
        .setApiId("1003")
        .setAppId("2001")
        .setApiMethod("GET")
        .setApiPathSegments(Map.of(
            "0", "user",
            "1", "list",
            "2", "name",
            "3", "11111"
        ))
        .setApiParamConfig(List.of(new ApiParamConfig().setApiParamIndex(3).setApiParamName("nid")))
    );
    apiList.add(new ResApi()
        .setApiId("1004")
        .setAppId("2001")
        .setApiMethod("POST")
        .setApiPathSegments(Map.of(
            "0", "user",
            "1", "list",
            "2", "name",
            "3", "11111"
        ))
        .setApiParamConfig(List.of(new ApiParamConfig().setApiParamIndex(2).setApiParamName("property")))
    );

    for (ResApi resApi : apiList) {
      apiMatchService.addResApi(resApi);
    }
  }

  // @Test
  void getApiId() {
    //GET /user/list/all全等匹配
    Long apiId1 = apiMatchService.getApiId("2001", "GET", Map.of(
        "0", "user",
        "1", "list",
        "2", "all"
    ), null);
    assertEquals(1001, apiId1);

    //GET /user/list
    Long apiId2 = apiMatchService.getApiId("2001", "GET", Map.of(
        "0", "user",
        "1", "list"
    ), null);
    assertEquals(1002, apiId2);

    //POST /user/list 没有
    Long apiId3 = apiMatchService.getApiId("2001", "POST", Map.of(
        "0", "user",
        "1", "list"
    ), null);
    assertNull(apiId3);

    //GET /user/list/name/11111全等
    Long apiId4 = apiMatchService.getApiId("2001", "GET", Map.of(
        "0", "user",
        "1", "list",
        "2", "name",
        "3", "11111"
    ), null);
    assertEquals(1003, apiId4);

    //POST /user/list/name/11111全等
    Long apiId5 = apiMatchService.getApiId("2001", "POST", Map.of(
        "0", "user",
        "1", "list",
        "2", "name",
        "3", "11111"
    ), null);
    assertEquals(1004, apiId5);

    //POST /user/list/age/11111参数匹配
    Long apiId6 = apiMatchService.getApiId("2001", "POST", Map.of(
        "0", "user",
        "1", "list",
        "2", "age",
        "3", "11111"
    ), null);
    assertEquals(1004, apiId6);

    Long apiId7 = apiMatchService.getApiId("2001", "GET", Map.of(
        "0", "user",
        "1", "list",
        "2", "name",
        "3", "2222"
    ), null);
    assertEquals(1003, apiId7);

    Long apiId8 = apiMatchService.getApiId("2001", "POST", Map.of(
        "0", "user",
        "1", "list",
        "2", "name",
        "3", "2222"
    ), null);
    assertNull(apiId8);
  }
}