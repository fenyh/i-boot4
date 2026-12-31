package {{package}};

import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class {{model}}Service extends ServiceImpl<{{model}}Mapper, {{model}}> {
{{#detail}}    private final {{model}}LineService lines;
{{/detail}}{{#lookup}}    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public java.util.List<java.util.Map<String, Object>> choices() {
        return jdbc.queryForList("SELECT id::text AS value, {{lookupLabel}} AS label FROM {{lookupTable}} ORDER BY {{lookupLabel}}, id");
    }
{{/lookup}}
    public PageResult<{{model}}> pageByKeyword({{model}}PageDto query) {
        var chain = queryChain().from({{model}}.class)
                .like({{model}}::get{{search}}, query.getKeyword(), StringUtils.hasText(query.getKeyword())){{filterConditions}}
                .orderBy({{model}}::getId, false);
{{#tree}}        var result = new PageResult<{{model}}>();
        result.setList(chain.list());
        result.setSize(result.getList().size());
        return result;
{{/tree}}{{#flat}}        return new PageResult<>(chain.page(new Page<{{model}}>(query.getPageIndex(), query.getPageSize())));
{{/flat}}    }
{{#tree}}
    public java.util.List<{{model}}> parents() {
        return queryChain().select({{model}}::getId, {{model}}::get{{search}}, {{model}}::get{{parent}}).list();
    }

    private void checkParent({{model}} row) {
        var seen = new java.util.HashSet<Long>();
        seen.add(row.getId());
        Long id = row.get{{parent}}();
        while (id != null) {
            if (!seen.add(id)) throw new IllegalArgumentException("不能将自己或下级设为上级");
            var parent = getById(id);
            if (parent == null) throw new IllegalArgumentException("上级不存在");
            id = parent.get{{parent}}();
        }
    }
{{/tree}}{{#detail}}
    public java.util.List<{{model}}Line> details(Long id) {
        return lines.queryChain().eq({{model}}Line::get{{fk}}, id).orderBy({{model}}Line::getId, true).list();
    }

    private void saveLines({{model}} row) {
        var existing = new java.util.HashSet<Long>();
        for (var line : details(row.getId())) existing.add(line.getId());
        for (var line : row.getDetails()) {
            line.set{{fk}}(row.getId());
            if (line.getId() == null) {
                lines.save(line);
            } else {
                if (!existing.remove(line.getId())) throw new IllegalArgumentException("明细不属于当前记录或重复提交");
                lines.updateById(line, false);
            }
        }
        if (!existing.isEmpty()) lines.removeByIds(existing);
    }
{{/detail}}
    @Transactional
    public Long create({{model}} row) {
        row.setId(null);
{{#tree}}        checkParent(row);
{{/tree}}        save(row);
{{#detail}}        saveLines(row);
{{/detail}}        return row.getId();
    }

    @Transactional
    public boolean edit({{model}} row) {
{{#tree}}        checkParent(row);
{{/tree}}        if (!updateById(row, false)) throw new IllegalArgumentException("记录不存在");
{{#detail}}        saveLines(row);
{{/detail}}        return true;
    }

    @Transactional
    public boolean delete(Long id) {
{{#tree}}        if (queryChain().eq({{model}}::get{{parent}}, id).count() > 0) throw new IllegalArgumentException("请先移除下级");
{{/tree}}{{#detail}}        lines.remove(com.mybatisflex.core.query.QueryWrapper.create().eq({{model}}Line::get{{fk}}, id));
{{/detail}}        if (!removeById(id)) throw new IllegalArgumentException("记录不存在");
        return true;
    }
}
