package {{package}};

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/biz/{{key}}")
public class {{model}}Controller {
    private final {{model}}Service service;

    @GetMapping("/page")
    @SaCheckPermission("biz:{{key}}:page")
    public PageResult<{{model}}> page({{model}}PageDto query) {
        return service.pageByKeyword(query);
    }

    @PostMapping("/add")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.ADD)
    @SaCheckPermission("biz:{{key}}:add")
    public Long add(@Valid @RequestBody {{model}} row) {
        row.setId(null);
        service.save(row);
        return row.getId();
    }

    @PostMapping("/update")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("biz:{{key}}:update")
    public boolean update(@Valid @RequestBody {{model}} row) {
        if (row.getId() == null) throw new IllegalArgumentException("缺少记录 ID");
        return service.updateById(row, false);
    }

    @PostMapping("/del")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.DEL)
    @SaCheckPermission("biz:{{key}}:del")
    public boolean delete(@Valid @RequestBody BaseValidIdIdDto row) {
        return service.removeById(row.getId());
    }
}
