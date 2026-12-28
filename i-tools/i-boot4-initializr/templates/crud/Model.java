package {{package}};

import com.i.boot.mybatis.pojo.BaseIdEntity;
import com.mybatisflex.annotation.Table;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Table("{{table}}")
public class {{model}} extends BaseIdEntity {
{{declarations}}
}
