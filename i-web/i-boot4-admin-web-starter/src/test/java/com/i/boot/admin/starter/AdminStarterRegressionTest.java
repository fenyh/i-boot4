package com.i.boot.admin.starter;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.spring.SaTokenContextForSpringInJakartaServlet;
import cn.dev33.satoken.stp.StpUtil;
import com.i.boot.admin.starter.configuration.SaTokenConfigure;
import com.i.boot.admin.starter.configuration.StpInterfaceImpl;
import com.i.boot.admin.starter.dto.SysUserOutDto;
import com.i.boot.admin.starter.mapper.SysMenuMapper;
import com.i.boot.admin.starter.mapper.SysRoleMapper;
import com.i.boot.admin.starter.mapper.SysUserMapper;
import com.i.boot.admin.starter.mapper.SysUserRoleMapper;
import com.i.boot.admin.starter.service.impl.SysMenuServiceImpl;
import com.i.boot.admin.starter.service.impl.SysRoleServiceImpl;
import com.i.boot.web.core.configuration.GlobalRestControllerAdvice;
import com.i.boot.web.core.controller.SysFileController;
import com.i.boot.web.core.dto.BasePageDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.mapper.SysFileDetailMapper;
import com.i.boot.web.core.service.SysFileDetailService;
import com.i.boot.web.core.service.impl.SysFileDetailServiceImpl;
import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.MybatisFlexBootstrap;
import com.mybatisflex.core.dialect.DbType;
import org.flywaydb.core.Flyway;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminStarterRegressionTest {

    private static MybatisFlexBootstrap bootstrap;
    private static SysRoleServiceImpl roleService;
    private static SysFileDetailService fileService;
    private static AnnotationConfigWebApplicationContext context;
    private static MockMvc adminMvc;

    @BeforeAll
    static void setUp() {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:admin_regression;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        new ResourceDatabasePopulator(new ClassPathResource("admin-regression.sql")).execute(source);
        Flyway.configure()
                .dataSource(source)
                .baselineOnMigrate(true)
                .baselineVersion("20260328")
                .load()
                .migrate();
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(source);
        assertEquals(4, jdbc.queryForObject("""
                SELECT count(*) FROM sys_role_menu r JOIN sys_menu m ON r.menu_id = m.id
                WHERE role_id = 1 AND m.permission_mark LIKE 'sys:dic:data:%'
                """, Integer.class));
        FlexGlobalConfig.getDefaultConfig().setPrintBanner(false);
        FlexGlobalConfig.getDefaultConfig().setDbType(DbType.POSTGRE_SQL);
        bootstrap = new MybatisFlexBootstrap()
                .setDataSource(source)
                .addMapper(SysRoleMapper.class)
                .addMapper(SysUserMapper.class)
                .addMapper(SysUserRoleMapper.class)
                .addMapper(SysMenuMapper.class)
                .addMapper(SysFileDetailMapper.class)
                .start();

        roleService = new SysRoleServiceImpl();
        ReflectionTestUtils.setField(roleService, "mapper", bootstrap.getMapper(SysRoleMapper.class));
        SysMenuServiceImpl menuService = new SysMenuServiceImpl();
        ReflectionTestUtils.setField(menuService, "mapper", bootstrap.getMapper(SysMenuMapper.class));
        fileService = new SysFileDetailServiceImpl();
        ReflectionTestUtils.setField(fileService, "mapper", bootstrap.getMapper(SysFileDetailMapper.class));
        StpInterfaceImpl permissions = new StpInterfaceImpl();
        ReflectionTestUtils.setField(permissions, "sysRoleService", roleService);
        ReflectionTestUtils.setField(permissions, "sysMenuService", menuService);
        SaManager.setStpInterface(permissions);
        SaManager.setSaTokenContext(new SaTokenContextForSpringInJakartaServlet());
        SaManager.getConfig().setIsLog(false);

        context = fileContext("/sys/admin/file", true);
        adminMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterAll
    static void tearDown() {
        context.close();
    }

    @Test
    void roleMembersHaveStablePagesAndMatchingTotal() {
        PageResult<SysUserOutDto> first = members(2L, 1);
        assertEquals(3, first.getSize());
        assertEquals(2, first.getPages());
        assertEquals(List.of(101L, 103L), first.getList().stream().map(SysUserOutDto::getId).toList());

        PageResult<SysUserOutDto> second = members(2L, 2);
        assertEquals(3, second.getSize());
        assertEquals(List.of(105L), second.getList().stream().map(SysUserOutDto::getId).toList());
    }

    @Test
    void roleMembersSupportEmptyAndOutOfRangePages() {
        PageResult<SysUserOutDto> empty = members(999L, 1);
        assertEquals(0, empty.getSize());
        assertEquals(List.of(), empty.getList());
        PageResult<SysUserOutDto> beyondLast = members(2L, 3);
        assertEquals(3, beyondLast.getSize());
        assertEquals(List.of(), beyondLast.getList());
    }

    @Test
    void anonymousUsersCannotListFiles() throws Exception {
        adminMvc.perform(get("/sys/admin/file/page"))
                .andExpect(result -> assertInstanceOf(NotLoginException.class, result.getResolvedException()));
    }

    @Test
    void loggedInUsersWithoutFilePermissionCannotListFiles() throws Exception {
        String token = StpUtil.getStpLogic().createLoginSession(102L);
        adminMvc.perform(get("/sys/admin/file/page").header(StpUtil.getTokenName(), token))
                .andExpect(result -> assertInstanceOf(NotPermissionException.class, result.getResolvedException()));
    }

    @Test
    void authorizedUsersCanFilterFilesWithoutExposingStorageDetails() throws Exception {
        String token = StpUtil.getStpLogic().createLoginSession(101L);
        adminMvc.perform(get("/sys/admin/file/page")
                        .header(StpUtil.getTokenName(), token)
                        .param("originalFilename", "alpha")
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.list.length()").value(1))
                .andExpect(jsonPath("$.list[0].originalFilename").value("alpha-2.txt"))
                .andExpect(jsonPath("$.list[0].url").value("/file/alpha-2.txt"))
                .andExpect(jsonPath("$.list[0].basePath").doesNotExist())
                .andExpect(jsonPath("$.list[0].path").doesNotExist())
                .andExpect(jsonPath("$.list[0].uploadId").doesNotExist())
                .andExpect(jsonPath("$.list[0].hashInfo").doesNotExist());
    }

    @Test
    void apiReusesFileListingWithoutAdminMenuPermission() throws Exception {
        try (AnnotationConfigWebApplicationContext apiContext = fileContext("/api/file", false)) {
            MockMvc apiMvc = MockMvcBuilders.webAppContextSetup(apiContext).build();
            String token = StpUtil.getStpLogic().createLoginSession(102L);
            apiMvc.perform(get("/api/file/page")
                            .header(StpUtil.getTokenName(), token)
                            .param("originalFilename", "alpha")
                            .param("pageSize", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(2))
                    .andExpect(jsonPath("$.list[0].originalFilename").value("alpha-2.txt"))
                    .andExpect(jsonPath("$.list[0].basePath").doesNotExist());
            apiMvc.perform(get("/sys/admin/file/page"))
                    .andExpect(result -> assertInstanceOf(NoHandlerFoundException.class, result.getResolvedException()));
        }
    }

    @Test
    void apiFileListingStillRequiresLogin() throws Exception {
        try (AnnotationConfigWebApplicationContext apiContext = fileContext("/api/file", false)) {
            MockMvc apiMvc = MockMvcBuilders.webAppContextSetup(apiContext).build();
            apiMvc.perform(get("/api/file/page"))
                    .andExpect(result -> assertInstanceOf(NotLoginException.class, result.getResolvedException()));
        }
    }

    @Test
    void adminPermissionFollowsConfiguredPrefixWithContextPath() throws Exception {
        try (AnnotationConfigWebApplicationContext customContext = fileContext("/custom/files", true)) {
            MockMvc customMvc = MockMvcBuilders.webAppContextSetup(customContext).build();
            String deniedToken = StpUtil.getStpLogic().createLoginSession(102L);
            customMvc.perform(get("/apis/custom/files/page").contextPath("/apis")
                            .header(StpUtil.getTokenName(), deniedToken))
                    .andExpect(result -> assertInstanceOf(NotPermissionException.class, result.getResolvedException()));
            String allowedToken = StpUtil.getStpLogic().createLoginSession(101L);
            customMvc.perform(get("/apis/custom/files/page").contextPath("/apis")
                            .header(StpUtil.getTokenName(), allowedToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(3));
        }
    }

    private PageResult<SysUserOutDto> members(Long roleId, int pageIndex) {
        BaseValidIdIdDto role = new BaseValidIdIdDto();
        role.setId(roleId);
        BasePageDto page = new BasePageDto();
        page.setPageIndex(pageIndex);
        page.setPageSize(2);
        return roleService.roleListUser(role, page);
    }

    private static AnnotationConfigWebApplicationContext fileContext(String prefix, boolean admin) {
        SysFileController controller = new SysFileController();
        ReflectionTestUtils.setField(controller, "sysFileDetailService", fileService);
        AnnotationConfigWebApplicationContext fileContext = new AnnotationConfigWebApplicationContext();
        fileContext.setServletContext(new MockServletContext());
        fileContext.getEnvironment().getPropertySources().addFirst(new MapPropertySource(
                "file-test", Map.of("i-boot.file-upload.url-prefix", prefix)));
        fileContext.addBeanFactoryPostProcessor(
                beanFactory -> beanFactory.registerSingleton("sysFileController", controller));
        fileContext.register(WebConfiguration.class);
        if (admin) {
            fileContext.register(SaTokenConfigure.class);
        }
        fileContext.refresh();
        return fileContext;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @Import(GlobalRestControllerAdvice.class)
    static class WebConfiguration {
    }
}
