package com.flm.appointment.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Configuration
public class ExecutorConfig {

	@Bean(name ="feignExecutor")
	public Executor feignExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		
		executor.setCorePoolSize(8);
		executor.setMaxPoolSize(16);
		executor.setQueueCapacity(100);
		executor.setThreadNamePrefix("feign-exec-");
		executor.setTaskDecorator(requestContextTaskDecorator());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
		return executor;
	}

	private TaskDecorator requestContextTaskDecorator() {
		return runnable -> {
			RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
			return () -> {
				try {
					if (requestAttributes != null) RequestContextHolder.setRequestAttributes(requestAttributes);
					runnable.run();
				} finally {
					RequestContextHolder.resetRequestAttributes();
				}
			};
		};
	}
}