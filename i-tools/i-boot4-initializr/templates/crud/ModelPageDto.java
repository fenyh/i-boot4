package {{package}};

import com.i.boot.web.core.dto.BasePageDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class {{model}}PageDto extends BasePageDto {
    private String keyword;{{filterFields}}
}
