package com.dbappsecurity.aas;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.PageUtil;
import com.dbappsecurity.aas.boot.DataEyeVersionInit;
import com.dbappsecurity.aas.boot.LogAuditAggInit;
import com.dbappsecurity.aas.boot.RiskBehaviorIpPortRelationInit;
import com.dbappsecurity.aas.boot.ServiceEnvironmentProperties;
import com.dbappsecurity.aas.boot.ServiceLocker;
import com.dbappsecurity.aas.boot.ServiceShutdownTimer;
import com.dbappsecurity.aas.boot.VersionBanner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * AAS服务启动入口
 *
 * @author spike.wang
 * @ClassName AasApplication.java
 * @createTime 2022/04/11 19:17:00
 */
@EnableRetry
@EnableAsync
@SpringBootApplication
public class AASApplication {


	public static void main(final String[] args) {
		//如果只传了版本参数，则打印参数后退出
		VersionBanner versionBanner = new VersionBanner();
		for (String arg : args) {
			if (CharSequenceUtil.equalsAnyIgnoreCase(arg,
					"-v",
					"--v",
					"--version",
					"-version")) {
				//当有这些参数时，仅仅打印版本号并退出
				versionBanner.printVersion();

				return;
			}
		}

		//确保同一时刻整个系统只有一个audit进程在执行，效果类似Windows上的mutex，Linux上的pthread中的mutex
		ServiceLocker.tryLock();

		//注册JVM关闭保护，当JVM收到关闭信号超过10分钟依然没有关闭成功，则强行关闭进程
		ServiceShutdownTimer.register();

		//初始化一些类库的公共配置，这些配置关乎全局，初始化的时机要求非常早，必须在Spring容器启动之前初始化
		initCommonStaticConfig();

		//开始启动Spring Boot主逻辑

		//构建Spring容器
		SpringApplication springApplication = new SpringApplicationBuilder(AASApplication.class)
				.banner(versionBanner)
				.listeners(new DataEyeVersionInit(), new LogAuditAggInit(), new RiskBehaviorIpPortRelationInit())
				.properties(new ServiceEnvironmentProperties())
				.build();

		//主逻辑启动
		try {
			springApplication.run(args);
		} catch (Exception e) {
			//一旦Spring容器启动失败，直接给JVM发送退出信号，让进程主动退出
			//如果不主动发出退出信号，一些非守护线程，如kafka消费者线程，会造成JVM一直不关闭
			System.exit(1);
			throw e;
		}
	}



	/**
	 * 初始化各种需要静态方式初始化的方法，这些配置在项目中很重要，需要非常早的时机进行初始化（比Spring容器初始化都要早）
	 *
	 * @author spike.wang
	 * @date 2021/11/19 10:02
	 */
	private static void initCommonStaticConfig() {
		//所有的分页都是从1开始
		PageUtil.setFirstPageNo(1);
	}


}
