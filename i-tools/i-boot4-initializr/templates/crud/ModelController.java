package {{package}};

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.AssistantTable;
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
    @AssistantTable({{model}}.class)
    public PageResult<{{model}}> page({{model}}PageDto query) {
        return service.pageByKeyword(query);
    }

{{#tree}}    @GetMapping("/parents")
    @SaCheckPermission("biz:{{key}}:page")
    public java.util.List<{{model}}> parents() {
        return service.parents();
    }

{{/tree}}{{#lookup}}    @GetMapping("/choices")
    @SaCheckPermission("biz:{{key}}:page")
    public java.util.List<java.util.Map<String, Object>> choices() {
        return service.choices();
    }

{{/lookup}}{{#detail}}    @GetMapping("/details")
    @SaCheckPermission("biz:{{key}}:page")
    @AssistantTable({{model}}Line.class)
    public java.util.List<{{model}}Line> details(@RequestParam Long id) {
        return service.details(id);
    }

{{/detail}}    @PostMapping("/add")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.ADD)
    @SaCheckPermission("biz:{{key}}:add")
    public Long add(@Valid @RequestBody {{model}} row) {
        return service.create(row);
    }

    @PostMapping("/update")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("biz:{{key}}:update")
    public boolean update(@Valid @RequestBody {{model}} row) {
        if (row.getId() == null) throw new IllegalArgumentException("缺少记录 ID");
        return service.edit(row);
    }

    @PostMapping("/del")
    @OperationLog(moduleName = "{{title}}", operation = OperationLogEnum.DEL)
    @SaCheckPermission("biz:{{key}}:del")
    public boolean delete(@Valid @RequestBody BaseValidIdIdDto row) {
        return service.delete(row.getId());
    }
}
