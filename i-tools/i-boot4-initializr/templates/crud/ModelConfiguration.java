package {{package}};

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackageClasses = {{model}}Mapper.class)
public class {{model}}Configuration {
}
