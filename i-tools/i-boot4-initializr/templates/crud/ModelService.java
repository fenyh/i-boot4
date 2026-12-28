package {{package}};

import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class {{model}}Service extends ServiceImpl<{{model}}Mapper, {{model}}> {
    public PageResult<{{model}}> pageByKeyword({{model}}PageDto query) {
        var page = queryChain().from({{model}}.class)
                .like({{model}}::get{{search}}, query.getKeyword(), StringUtils.hasText(query.getKeyword()))
                .orderBy({{model}}::getId, false)
                .page(new Page<{{model}}>(query.getPageIndex(), query.getPageSize()));
        return new PageResult<>(page);
    }
}
