package poem;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.net.URLEncoder;

public class Portal extends HttpServlet {
    static String e(Object v) {
        return v == null ? ""
                : v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                        .replace("'", "&#39;");
    }

    static String p(HttpServletRequest r, String k) {
        String s = r.getParameter(k);
        return s == null ? "" : s.trim();
    }

    static int n(HttpServletRequest r, String k) {
        return Integer.parseInt(p(r, k));
    }

    static int id(Map<String, Object> m, String k) {
        return ((Number) m.get(k)).intValue();
    }

    static String enc(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Exception x) {
            return "";
        }
    }

    static String link(String a, String text) {
        return "<a href='app?" + e(a) + "'>" + e(text) + "</a>";
    }

    static String input(String k, String label, String val) {
        return "<label>" + e(label) + "<input name='" + k + "' value='" + e(val) + "'></label>";
    }

    static String area(String k, String label, Object val) {
        return "<label>" + e(label) + "<textarea name='" + k + "'>" + e(val) + "</textarea></label>";
    }

    static String hidden(String k, Object v) {
        return "<input type='hidden' name='" + k + "' value='" + e(v) + "'>";
    }

    static String form(HttpServletRequest r, String action) {
        return "<form method='post' action='app'>" + hidden("a", action) + hidden("csrf", token(r));
    }

    static String token(HttpServletRequest r) {
        HttpSession s = r.getSession();
        if (s.getAttribute("csrf") == null)
            s.setAttribute("csrf", UUID.randomUUID().toString());
        return s.getAttribute("csrf").toString();
    }

    static String button(String t) {
        return "<button>" + e(t) + "</button></form>";
    }

    static Map<String, Object> user(HttpServletRequest r) throws Exception {
        Object uid = r.getSession().getAttribute("uid");
        if (uid == null)
            return null;
        Map<String, Object> u = DB
                .one("SELECT * FROM app_user JOIN sys_role USING(role_id) WHERE user_id=? AND status='正常'", uid);
        if (u == null)
            r.getSession().removeAttribute("uid");
        return u;
    }

    static boolean staff(Map<String, Object> u) {
        return u != null && !"普通读者".equals(u.get("role_name"));
    }

    static boolean admin(Map<String, Object> u) {
        return u != null && "系统管理员".equals(u.get("role_name"));
    }

    static void require(boolean b) {
        if (!b)
            throw new IllegalArgumentException("请登录或使用有权限的账号");
    }

    static String select(String name, String label, List<Map<String, Object>> rows, String key, String value,
            String chosen, boolean all) {
        StringBuilder b = new StringBuilder("<label>" + e(label) + "<select name='" + name + "'>");
        if (all)
            b.append("<option value=''>全部</option>");
        for (Map<String, Object> m : rows) {
            String v = m.get(key).toString();
            b.append("<option value='" + e(v) + "'" + (v.equals(chosen) ? " selected" : "") + ">" + e(m.get(value))
                    + "</option>");
        }
        return b.append("</select></label>").toString();
    }

    static String opts(String name, String label, String selected, String... values) {
        StringBuilder b = new StringBuilder("<label>" + e(label) + "<select name='" + name + "'>");
        for (String v : values)
            b.append("<option" + (v.equals(selected) ? " selected" : "") + ">" + e(v) + "</option>");
        return b.append("</select></label>").toString();
    }

    static String cards(List<Map<String, Object>> list) {
        StringBuilder b = new StringBuilder("<div class='grid'>");
        for (Map<String, Object> m : list)
            b.append("<article><h2>" + link("a=detail&id=" + m.get("poem_id"), m.get("title").toString())
                    + "</h2><small>" + e(m.get("dynasty_name")) + " · " + e(m.get("poet_name")) + " · "
                    + e(m.get("genre_name")) + "</small><p>" + e(m.get("famous_line")) + "</p><small>浏览 "
                    + e(m.get("view_count")) + " · 评分 " + e(m.get("avg_score")) + "</small></article>");
        return b.append(list.isEmpty() ? "<p>暂无符合条件的作品。</p></div>" : "</div>").toString();
    }

    static String table(List<Map<String, Object>> rows) {
        if (rows.isEmpty())
            return "<p>暂无记录</p>";
        StringBuilder b = new StringBuilder("<div class='scroll'><table><thead><tr>");
        for (String k : rows.get(0).keySet())
            b.append("<th>" + e(k) + "</th>");
        b.append("</tr></thead><tbody>");
        for (Map<String, Object> m : rows) {
            b.append("<tr>");
            for (Object v : m.values())
                b.append("<td>" + e(v) + "</td>");
            b.append("</tr>");
        }
        return b.append("</tbody></table></div>").toString();
    }

    static void page(HttpServletRequest r, HttpServletResponse s, Map<String, Object> u, String title, String body)
            throws IOException {
        s.setContentType("text/html;charset=UTF-8");
        s.getWriter().print(
                "<!doctype html><html lang='zh-CN'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>"
                        + e(title)
                        + " · 诗词赏析收纳平台</title><link rel='stylesheet' href='style.css'></head><body><nav><strong>墨笺诗馆</strong><div><a href='page1.jsp'>首页</a> "
                        + link("a=list", "诗词检索") + " " + link("a=rank", "排行榜") + " " + link("a=stats", "统计") + " "
                        + (u == null ? link("a=login", "登录") + " " + link("a=register", "注册")
                                : link("a=favorites", "我的收藏") + " " + (staff(u) ? link("a=manage", "后台管理") : "")
                                        + " <span>" + e(u.get("username")) + "</span>" + form(r, "logout")
                                        + button("退出"))
                        + "</div></nav><main><h1>" + e(title) + "</h1>" + body
                        + "</main><footer>诗词赏析收纳平台 · Web 程序设计</footer></body></html>");
    }

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException {
        r.setCharacterEncoding("UTF-8");
        Map<String, Object> u = null;
        try {
            u = user(r);
            String a = p(r, "a"), body = "", title = "诗词检索";
            switch (a) {

                case "login":
                case "register":
                    title = a.equals("login") ? "登录" : "注册";

                    body = "<div class='auth-container'>"
                            + form(r, a)
                            + "<div class='auth-fields'>"

                            + "<label>用户名"
                            + "<input type='text' name='username' "
                            + "placeholder='请输入用户名' required>"
                            + "</label>"

                            + "<label>密码"
                            + "<input type='password' name='password' "
                            + "placeholder='请输入密码（至少8位）' "
                            + "required minlength='8'>"
                            + "</label>"

                            + (a.equals("register")
                                    ? "<label>昵称"
                                            + "<input type='text' name='nickname' "
                                            + "placeholder='请输入昵称'>"
                                            + "</label>"

                                            + "<label>邮箱（可选）"
                                            + "<input type='email' name='email' "
                                            + "placeholder='请输入邮箱'>"
                                            + "</label>"
                                    : "")

                            + "</div>"
                            + button(title)

                            + "<div class='auth-switch'>"
                            + (a.equals("login")
                                    ? "还没有账号？<a href='app?a=register'>立即注册</a>"
                                    : "已有账号？<a href='app?a=login'>立即登录</a>")
                            + "</div>"
                            + "</div>";

                    break;

                case "detail": {
                    int pid = n(r, "id");
                    Map<String, Object> m = DB.one("SELECT * FROM v_poem_detail WHERE poem_id=? AND status='已发布'", pid);
                    require(m != null);
                    DB.x("INSERT INTO read_log(poem_id,user_id,ip_address) VALUES(?,?,?)", pid,
                            u == null ? null : u.get("user_id"), r.getRemoteAddr());
                    title = m.get("title").toString();
                    StringBuilder b = new StringBuilder("<article class='reading'><small>" + e(m.get("dynasty_name"))
                            + " · " + e(m.get("poet_name")) + " · " + e(m.get("genre_name"))
                            + "</small><div class='verse'>" + e(m.get("content")) + "</div><h2>创作背景</h2><p>"
                            + e(m.get("background")) + "</p><h2>诗词赏析</h2><p>" + e(m.get("appreciation"))
                            + "</p></article><h2>题材与选本</h2>"
                            + table(DB.q(
                                    "SELECT theme_name AS 题材 FROM theme JOIN poem_theme USING(theme_id) WHERE poem_id=?",
                                    pid))
                            + table(DB.q(
                                    "SELECT anthology_name AS 选本 FROM anthology JOIN anthology_poem USING(anthology_id) WHERE poem_id=?",
                                    pid)));
                    if (u != null) {
                        boolean f = DB.one("SELECT fav_id FROM favorite WHERE user_id=? AND poem_id=?",
                                u.get("user_id"), pid) != null;
                        b.append(form(r, f ? "unfavorite" : "favorite") + hidden("id", pid)
                                + (f ? "" : input("note", "收藏备注", "")) + button(f ? "取消收藏" : "收藏作品"));
                        b.append("<h2>发表赏析评论</h2>" + form(r, "comment") + hidden("id", pid) + area("content", "评论", "")
                                + opts("score", "评分", "5", "1", "2", "3", "4", "5") + button("提交审核"));
                    } else
                        b.append("<p>" + link("a=login", "登录后收藏和评论") + "</p>");
                    b.append("<h2>读者评论</h2>" + table(DB.q(
                            "SELECT COALESCE(u.nickname,u.username) AS 读者,c.content AS 评论,c.score AS 评分,c.comment_time AS 时间 FROM `comment` c JOIN app_user u USING(user_id) WHERE c.poem_id=? AND c.status='通过' ORDER BY c.comment_time DESC",
                            pid)) + "<h2>同类推荐</h2>"
                            + cards(DB.q(
                                    "SELECT * FROM v_poem_detail WHERE status='已发布' AND genre_id=? AND poem_id<>? LIMIT 4",
                                    m.get("genre_id"), pid)));
                    body = b.toString();
                    break;
                }
                case "favorites":
                    require(u != null);
                    title = "我的收藏";
                    StringBuilder f = new StringBuilder();
                    for (Map<String, Object> m : DB.q(
                            "SELECT * FROM v_user_favorite WHERE user_id=? ORDER BY fav_time DESC", u.get("user_id")))
                        f.append("<article><h2>"
                                + ("已发布".equals(m.get("status"))
                                        ? link("a=detail&id=" + m.get("poem_id"), m.get("title").toString())
                                        : e(m.get("title")) + "（已下架）")
                                + "</h2><p>" + e(m.get("note")) + "</p>" + form(r, "unfavorite")
                                + hidden("id", m.get("poem_id")) + button("取消收藏") + "</article>");
                    body = f.length() == 0 ? "<p>还没有收藏作品。</p>" : f.toString();
                    break;
                case "rank":
                    title = "诗词排行榜";
                    body = "<h2>浏览量排行</h2>" + cards(DB.q(
                            "SELECT * FROM v_poem_detail WHERE status='已发布' ORDER BY view_count DESC,poem_id LIMIT 10"))
                            + "<h2>评分排行</h2>" + cards(DB.q(
                                    "SELECT * FROM v_poem_detail WHERE status='已发布' AND comment_count>0 ORDER BY avg_score DESC,comment_count DESC LIMIT 10"));
                    break;
                case "stats":
                    title = "统计分析";
                    body = "<h2>朝代统计</h2>" + table(DB.q(
                            "SELECT d.dynasty_name AS 朝代,COUNT(DISTINCT o.poet_id) AS 诗人数,COUNT(p.poem_id) AS 作品数,COALESCE(SUM(p.view_count),0) AS 浏览量 FROM dynasty d LEFT JOIN poet o USING(dynasty_id) LEFT JOIN poem p ON p.poet_id=o.poet_id AND p.status='已发布' GROUP BY d.dynasty_id,d.dynasty_name ORDER BY MIN(d.start_year)"))
                            + "<h2>体裁统计</h2>"
                            + table(DB.q(
                                    "SELECT g.genre_name AS 体裁,COUNT(p.poem_id) AS 作品数 FROM genre g LEFT JOIN poem p ON p.genre_id=g.genre_id AND p.status='已发布' GROUP BY g.genre_id,g.genre_name"))
                            + "<h2>题材统计</h2>"
                            + table(DB
                                    .q("SELECT theme_name AS 题材,poem_count AS 作品数,poet_count AS 诗人数 FROM v_theme_stat"))
                            + "<h2>诗人统计</h2>"
                            + table(DB.q(
                                    "SELECT poet_name AS 诗人,dynasty_name AS 朝代,published_cnt AS 发布数,avg_score AS 平均分,total_views AS 浏览量 FROM v_poet_stat"))
                            + "<h2>选本统计</h2>" + table(DB.q(
                                    "SELECT a.anthology_name AS 选本,COUNT(p.poem_id) AS 作品数 FROM anthology a LEFT JOIN anthology_poem ap USING(anthology_id) LEFT JOIN poem p ON p.poem_id=ap.poem_id AND p.status='已发布' GROUP BY a.anthology_id,a.anthology_name"));
                    break;
                case "manage":
                    require(staff(u));
                    title = "后台管理";
                    body = manage(r, u);
                    break;
                case "edit":
                    require(staff(u));
                    title = "编辑诗词";
                    body = edit(r);
                    break;
                default: {
                    String kw = p(r, "keyword"), d = p(r, "dynasty"), g = p(r, "genre"), t = p(r, "theme"),
                            type = p(r, "type");
                    String sql = "SELECT * FROM v_poem_detail p WHERE status='已发布' AND CONCAT_WS(' ',title,poet_name,content,famous_line) LIKE ?";
                    List<Object> args = new ArrayList<>();
                    args.add("%" + kw + "%");
                    if (!d.isEmpty()) {
                        sql += " AND dynasty_id=?";
                        args.add(d);
                    }
                    if (!g.isEmpty()) {
                        sql += " AND genre_id=?";
                        args.add(g);
                    }
                    if (!t.isEmpty()) {
                        sql += " AND EXISTS(SELECT 1 FROM poem_theme pt WHERE pt.poem_id=p.poem_id AND pt.theme_id=?)";
                        args.add(t);
                    }
                    if (type.equals("tang"))
                        sql += " AND dynasty_name='唐' AND genre_id IN(SELECT genre_id FROM genre WHERE category='诗')";
                    if (type.equals("song"))
                        sql += " AND dynasty_name='宋' AND genre_id IN(SELECT genre_id FROM genre WHERE category='词')";
                    if (type.equals("yuan"))
                        sql += " AND dynasty_name='元' AND genre_id IN(SELECT genre_id FROM genre WHERE category='曲')";
                    int pg = p(r, "page").isEmpty() ? 1 : Math.max(1, n(r, "page"));
                    pg = Math.min(pg, 100000);
                    List<Map<String, Object>> results = DB
                            .q(sql + " ORDER BY poem_id LIMIT 13 OFFSET " + ((pg - 1) * 12), args.toArray());
                    boolean next = results.size() > 12;
                    if (next)
                        results.remove(12);
                    String base = "a=list&keyword=" + enc(kw) + "&dynasty=" + enc(d) + "&genre=" + enc(g) + "&theme="
                            + enc(t) + "&type=" + enc(type);
                    body = "<form action='app' method='get'>" + hidden("a", "list") + hidden("type", type)
                            + input("keyword", "标题 / 作者 / 正文 / 名句", kw)
                            + select("dynasty", "朝代", DB.q("SELECT * FROM dynasty ORDER BY start_year"), "dynasty_id",
                                    "dynasty_name", d, true)
                            + select("genre", "体裁", DB.q("SELECT * FROM genre"), "genre_id", "genre_name", g, true)
                            + select("theme", "题材", DB.q("SELECT * FROM theme"), "theme_id", "theme_name", t, true)
                            + button("检索") + link("a=list", "清除筛选") + cards(results) + "<p>第 " + pg + " 页 "
                            + (pg > 1 ? link(base + "&page=" + (pg - 1), "上一页") : "") + " "
                            + (next ? link(base + "&page=" + (pg + 1), "下一页") : "") + "</p>";
                }
            }
            page(r, s, u, title, body);
        } catch (Exception ex) {
            log("GET failed", ex);
            page(r, s, u, "操作提示",
                    "<p>" + e(ex instanceof IllegalArgumentException ? ex.getMessage() : "读取失败，请检查数据库配置及日志") + "</p>"
                            + link("a=list", "返回检索"));
        }
    }

    static String manage(HttpServletRequest r, Map<String, Object> u) throws Exception {
        StringBuilder b = new StringBuilder("<h2>诗词资源</h2>" + link("a=edit", "新增诗词"));
        for (Map<String, Object> m : DB
                .q("SELECT poem_id,title,poet_name,status FROM v_poem_detail ORDER BY poem_id DESC"))
            b.append("<article class='compact'>" + e(m.get("title")) + " · " + e(m.get("poet_name")) + " · "
                    + e(m.get("status")) + " " + link("a=edit&id=" + m.get("poem_id"), "编辑") + form(r, "deletePoem")
                    + hidden("id", m.get("poem_id"))
                    + "<button onclick=\"return confirm('确定删除作品及关联记录？')\">删除</button></form></article>");
        b.append("<h2>评论审核</h2>");
        for (Map<String, Object> m : DB.q(
                "SELECT c.comment_id,p.title,u.username,c.content,c.score,c.status FROM `comment` c JOIN poem p USING(poem_id) JOIN app_user u USING(user_id) ORDER BY c.comment_time DESC"))
            b.append("<article>" + e(m.get("title")) + " · " + e(m.get("username")) + "<p>" + e(m.get("content")) + "（"
                    + e(m.get("score")) + "分）</p>" + form(r, "review") + hidden("id", m.get("comment_id"))
                    + opts("status", "审核状态", m.get("status").toString(), "待审核", "通过", "屏蔽") + button("保存")
                    + "</article>");
        b.append("<h2>基础资料</h2>");
        for (String kind : new String[] { "dynasty", "genre", "theme", "poet", "anthology" }) {
            String label = kind.equals("dynasty") ? "朝代"
                    : kind.equals("genre") ? "体裁" : kind.equals("theme") ? "题材" : kind.equals("poet") ? "诗人" : "选本";
            b.append("<details><summary>" + label + "维护</summary>"
                    + table(DB.q("SELECT " + kind + "_id AS 编号," + kind + "_name AS 名称 FROM " + kind))
                    + form(r, "addDict") + hidden("kind", kind) + input("name", label + "名称", "")
                    + (kind.equals("poet")
                            ? select("dynasty", "朝代", DB.q("SELECT * FROM dynasty"), "dynasty_id", "dynasty_name", "",
                                    false)
                            : kind.equals("genre") ? opts("category", "大类", "诗", "诗", "词", "曲", "其他") : "")
                    + button("新增") + "</details>");
        }
        if (admin(u)) {
            b.append("<h2>用户与角色</h2>");
            for (Map<String, Object> m : DB.q("SELECT user_id,username,role_id,status FROM app_user"))
                b.append("<article>" + e(m.get("username")) + form(r, "userUpdate") + hidden("id", m.get("user_id"))
                        + select("role", "角色", DB.q("SELECT * FROM sys_role"), "role_id", "role_name",
                                m.get("role_id").toString(), false)
                        + opts("status", "账号状态", m.get("status").toString(), "正常", "禁用") + button("保存") + "</article>");
        }
        return b.toString();
    }

    static String edit(HttpServletRequest r) throws Exception {
        boolean existing = !p(r, "id").isEmpty();
        Map<String, Object> m = existing ? DB.one("SELECT * FROM poem WHERE poem_id=?", n(r, "id")) : new HashMap<>();
        require(m != null);
        String b = form(r, "savePoem") + hidden("id", m.get("poem_id"));
        if (existing)
            b += "<p>标题与作者不可修改：" + e(m.get("title")) + "</p>";
        else
            b += input("title", "标题", "")
                    + select("poet", "作者", DB.q("SELECT * FROM poet"), "poet_id", "poet_name", "", false);
        b += select("genre", "体裁", DB.q("SELECT * FROM genre"), "genre_id", "genre_name",
                String.valueOf(m.get("genre_id")), false) + area("content", "正文", m.get("content"))
                + input("famous", "名句", m.get("famous_line") == null ? "" : m.get("famous_line").toString())
                + area("background", "创作背景", m.get("background")) + area("appreciation", "赏析", m.get("appreciation"))
                + opts("status", "发布状态", String.valueOf(m.get("status")), "草稿", "已发布", "已下架");
        for (String kind : new String[] { "theme", "anthology" }) {
            b += "<fieldset><legend>" + (kind.equals("theme") ? "题材" : "选本") + "</legend>";
            Set<Integer> selected = new HashSet<>();
            if (existing)
                for (Map<String, Object> row : DB.q("SELECT " + kind + "_id FROM "
                        + (kind.equals("theme") ? "poem_theme" : "anthology_poem") + " WHERE poem_id=?",
                        m.get("poem_id")))
                    selected.add(id(row, kind + "_id"));
            for (Map<String, Object> row : DB.q("SELECT * FROM " + kind)) {
                int i = id(row, kind + "_id");
                b += "<label class='check'><input type='checkbox' name='" + kind + "' value='" + i + "'"
                        + (selected.contains(i) ? " checked" : "") + ">" + e(row.get(kind + "_name")) + "</label>";
            }
            b += "</fieldset>";
        }
        return b + button("保存诗词");
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse s) throws IOException {
        r.setCharacterEncoding("UTF-8");
        Map<String, Object> u = null;
        try {
            require(token(r).equals(p(r, "csrf")));
            u = user(r);
            String a = p(r, "a"), target = "a=list";
            switch (a) {
                case "login": {
                    Map<String, Object> m = DB.one("SELECT * FROM app_user WHERE username=? AND status='正常'",
                            p(r, "username"));
                    if (m == null || !Passwords.verify(p(r, "password"), m.get("password_hash").toString()))
                        throw new IllegalArgumentException("账号或密码错误，或账号已禁用");
                    DB.x("UPDATE app_user SET last_login=NOW() WHERE user_id=?", m.get("user_id"));
                    r.changeSessionId();
                    r.getSession().setAttribute("uid", m.get("user_id"));
                    break;
                }
                case "register": {
                    String name = p(r, "username"), pass = p(r, "password"), email = p(r, "email");
                    require(name.matches("[\\p{L}\\p{N}_]{3,30}") && pass.length() >= 8 && pass.length() <= 100);
                    DB.x("INSERT INTO app_user(username,password_hash,nickname,email,role_id) VALUES(?,?,?,?,(SELECT role_id FROM sys_role WHERE role_name='普通读者'))",
                            name, Passwords.hash(pass), p(r, "nickname"), email.isEmpty() ? null : email);
                    target = "a=login";
                    break;
                }
                case "logout":
                    r.getSession().invalidate();
                    break;
                case "favorite":
                case "unfavorite":
                case "comment": {
                    require(u != null);
                    int pid = n(r, "id");
                    Object uid = u.get("user_id");
                    if (a.equals("favorite"))
                        DB.x("INSERT INTO favorite(user_id,poem_id,note) VALUES(?,?,?)", uid, pid, p(r, "note"));
                    else if (a.equals("unfavorite"))
                        DB.x("DELETE FROM favorite WHERE user_id=? AND poem_id=?", uid, pid);
                    else
                        DB.x("INSERT INTO `comment`(user_id,poem_id,content,score) VALUES(?,?,?,?)", uid, pid,
                                p(r, "content"), n(r, "score"));
                    target = a.equals("unfavorite") ? "a=favorites" : "a=detail&id=" + pid;
                    break;
                }
                case "review":
                    require(staff(u));
                    require(Arrays.asList("待审核", "通过", "屏蔽").contains(p(r, "status")));
                    DB.x("UPDATE `comment` SET status=? WHERE comment_id=?", p(r, "status"), n(r, "id"));
                    target = "a=manage";
                    break;
                case "deletePoem":
                    require(staff(u));
                    DB.x("DELETE FROM poem WHERE poem_id=?", n(r, "id"));
                    target = "a=manage";
                    break;
                case "addDict": {
                    require(staff(u));
                    String kind = p(r, "kind"), name = p(r, "name");
                    require(!name.isEmpty()
                            && Arrays.asList("dynasty", "genre", "theme", "poet", "anthology").contains(kind));
                    if (kind.equals("poet"))
                        DB.x("INSERT INTO poet(poet_name,dynasty_id) VALUES(?,?)", name, n(r, "dynasty"));
                    else if (kind.equals("genre"))
                        DB.x("INSERT INTO genre(genre_name,category) VALUES(?,?)", name, p(r, "category"));
                    else
                        DB.x("INSERT INTO " + kind + "(" + kind + "_name) VALUES(?)", name);
                    target = "a=manage";
                    break;
                }
                case "userUpdate":
                    require(admin(u));
                    require(n(r, "id") != id(u, "user_id"));
                    require(Arrays.asList("正常", "禁用").contains(p(r, "status")));
                    DB.x("UPDATE app_user SET role_id=?,status=? WHERE user_id=?", n(r, "role"), p(r, "status"),
                            n(r, "id"));
                    target = "a=manage";
                    break;
                case "savePoem": {
                    require(staff(u));
                    require(Arrays.asList("草稿", "已发布", "已下架").contains(p(r, "status")));
                    try (Connection c = DB.open()) {
                        c.setAutoCommit(false);
                        try {
                            int pid;
                            if (p(r, "id").isEmpty()) {
                                int poetId = n(r, "poet");
                                int dynastyId;
                                try (PreparedStatement st = DB.statement(c,
                                        "SELECT dynasty_id FROM poet WHERE poet_id=? FOR UPDATE", poetId);
                                        ResultSet poet = st.executeQuery()) {
                                    if (!poet.next())
                                        throw new IllegalArgumentException("作者不存在，请重新选择");
                                    dynastyId = poet.getInt("dynasty_id");
                                }
                                try (PreparedStatement st = c.prepareStatement(
                                        "INSERT INTO poem(title,poet_id,dynasty_id,genre_id,content,famous_line,background,appreciation,status) "
                                                + "VALUES(?,?,?,?,?,?,?,?,?)",
                                        Statement.RETURN_GENERATED_KEYS)) {
                                    Object[] vals = { p(r, "title"), poetId, dynastyId, n(r, "genre"), p(r, "content"),
                                            p(r, "famous"), p(r, "background"), p(r, "appreciation"), p(r, "status") };
                                    for (int i = 0; i < vals.length; i++)
                                        st.setObject(i + 1, vals[i]);
                                    st.executeUpdate();
                                    try (ResultSet keys = st.getGeneratedKeys()) {
                                        if (!keys.next())
                                            throw new SQLException("新增诗词后未取得作品编号");
                                        pid = keys.getInt(1);
                                    }
                                }
                            } else {
                                pid = n(r, "id");
                                try (PreparedStatement st = DB.statement(c,
                                        "UPDATE poem SET genre_id=?,content=?,famous_line=?,background=?,appreciation=?,status=? WHERE poem_id=?",
                                        n(r, "genre"), p(r, "content"), p(r, "famous"), p(r, "background"),
                                        p(r, "appreciation"), p(r, "status"), pid)) {
                                    st.executeUpdate();
                                }
                            }
                            for (String kind : new String[] { "theme", "anthology" }) {
                                String tbl = kind.equals("theme") ? "poem_theme" : "anthology_poem";
                                try (PreparedStatement st = DB.statement(c, "DELETE FROM " + tbl + " WHERE poem_id=?",
                                        pid)) {
                                    st.executeUpdate();
                                }
                                String[] vs = r.getParameterValues(kind);
                                if (vs != null)
                                    for (String v : vs)
                                        try (PreparedStatement st = DB.statement(c,
                                                "INSERT INTO " + tbl + "(poem_id," + kind + "_id) VALUES(?,?)", pid,
                                                Integer.parseInt(v))) {
                                            st.executeUpdate();
                                        }
                            }
                            c.commit();
                        } catch (Exception ex) {
                            c.rollback();
                            throw ex;
                        }
                    }
                    target = "a=manage";
                    break;
                }
                default:
                    throw new IllegalArgumentException("未知操作");
            }
            s.sendRedirect(r.getContextPath() + "/app?" + target);
        } catch (Exception ex) {
            log("POST failed", ex);
            String msg = ex instanceof IllegalArgumentException ? ex.getMessage()
                    : ex instanceof SQLException && "45000".equals(((SQLException) ex).getSQLState()) ? ex.getMessage()
                            : "操作失败，请检查输入是否重复、格式是否正确，或联系管理员查看日志。";
            page(r, s, u, "操作提示", "<p>" + e(msg) + "</p>" + link("a=list", "返回检索"));
        }
    }
}
