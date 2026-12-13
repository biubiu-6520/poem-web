<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>诗词赏析收纳平台</title>
    <link rel="stylesheet" href="style.css">

    <style>
        body {
            font-family: "SimSun", "宋体", serif;
            min-height: 100vh;
            position: relative;
        }

        body::before {
            content: "";
            position: fixed;
            inset: 0;
            background-image: url("images/bg.jpg");
            background-size: cover;
            background-position: center;
            background-repeat: no-repeat;
            opacity: 0.25;
            z-index: -2;
            pointer-events: none;
        }

        body::after {
            content: "";
            position: fixed;
            inset: 0;
            background: linear-gradient(180deg, rgba(255,255,255,0.55) 0%, rgba(240,249,252,0.6) 100%);
            z-index: -1;
            pointer-events: none;
        }

        .title-font {
            font-family: "SimSun", "宋体", serif;
            letter-spacing: 2px;
        }

        .nav-link {
            display: inline-block;
            padding: 6px 14px;
            border-radius: 999px;
            background-color: rgba(255, 255, 255, 0.8);
            border: 1px solid rgba(135, 206, 235, 0.4);
            color: #2c5d7a;
            transition: all 0.3s ease;
        }

        .nav-link:hover {
            background-color: #ffffff;
            color: #1d4863;
            box-shadow: 0 4px 12px rgba(135, 206, 235, 0.35);
            transform: translateY(-2px);
        }

        .category-card {
            background-color: rgba(255, 255, 255, 0.85);
            border: 1px solid rgba(135, 206, 235, 0.3);
            border-radius: 18px;
            padding: 30px 24px;
            backdrop-filter: blur(6px);
            transition: all 0.4s ease;
            position: relative;
            overflow: hidden;
        }

        .category-card::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            width: 4px;
            height: 100%;
            background: linear-gradient(180deg, #87CEEB, #b9e4f5);
            opacity: 0;
            transition: opacity 0.4s ease;
        }

        .category-card:hover {
            transform: translateY(-10px);
            box-shadow: 0 15px 30px rgba(135, 206, 235, 0.35);
            border-color: rgba(135, 206, 235, 0.55);
        }

        .category-card:hover::before {
            opacity: 1;
        }

        .btn-more {
            display: inline-block;
            padding: 8px 18px;
            border-radius: 999px;
            background-color: rgba(255, 255, 255, 0.9);
            border: 1px solid rgba(135, 206, 235, 0.45);
            color: #2c5d7a;
            transition: all 0.3s ease;
        }

        .btn-more:hover {
            background-color: #87CEEB;
            color: #ffffff;
            box-shadow: 0 6px 16px rgba(135, 206, 235, 0.45);
            transform: translateY(-2px);
        }

        @keyframes fadeUp {
            from {
                opacity: 0;
                transform: translateY(24px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .fade-up {
            animation: fadeUp 0.9s ease both;
        }

        .fade-up-1 { animation-delay: 0.1s; }
        .fade-up-2 { animation-delay: 0.25s; }
        .fade-up-3 { animation-delay: 0.4s; }
        .fade-up-4 { animation-delay: 0.55s; }

        .poem-card {
            background-color: rgba(255, 255, 255, 0.82);
            border: 1px solid rgba(135, 206, 235, 0.32);
            border-radius: 16px;
            padding: 24px;
            transition: all 0.4s ease;
        }

        .poem-card:hover {
            transform: translateY(-6px);
            box-shadow: 0 12px 24px rgba(135, 206, 235, 0.3);
        }
    </style>
</head>
<body>
    <main style="margin-top:0">
        <!-- 导航栏 -->
        <nav class="bg-white/75 shadow-sm sticky top-0 z-40" style="backdrop-filter: blur(10px);">
            <div class="max-w-6xl mx-auto px-6 py-4 text-center">
                <h1 class="text-2xl title-font text-sky-600 font-bold mb-4">墨笺诗馆</h1>
                <div class="space-x-3">
                    <a href="#" class="nav-link text-sm">首页</a>
                    <a href="#category" class="nav-link text-sm">分类</a>
                    <a href="app?a=list" class="nav-link text-sm">搜索</a>
                    <a href="app?a=login" class="nav-link text-sm">登录</a>
                    <a href="app?a=favorites" class="nav-link">我的收藏</a>
                    <a href="app?a=rank" class="nav-link">排行榜</a>
                    <a href="app?a=stats" class="nav-link">统计</a>
                    <a href="app?a=manage" class="nav-link">管理</a>
                </div>
            </div>
        </nav>

        <!-- 横幅 -->
        <section class="hero">
            <h2 class="text-4xl md:text-5xl title-font text-sky-700 font-bold mb-4 fade-up">
                品读千古诗词，感受华夏风雅
            </h2>
            <p class="text-gray-600 text-lg fade-up" style="animation-delay: 0.2s;">
                收录唐诗、宋词、元曲，一起领略古典文字之美
            </p>
            <form action="app" method="get">
                <input type="hidden" name="a" value="list">
                <input name="keyword" placeholder="搜索标题、作者、名句"><button>搜索诗词</button>
            </form>
        </section>

        <!-- 分类板块 -->
        <section id="category" class="max-w-6xl mx-auto px-6 pb-16 relative z-10">
            <h3 class="text-3xl title-font text-center text-sky-700 font-bold mb-3">诗词分类</h3>
            <div class="w-24 h-1 bg-sky-300 mx-auto mb-12 rounded-full"></div>

            <div class="grid">
                <!-- 唐诗 -->
                <div class="category-card fade-up fade-up-1">
                    <div class="text-sky-400 text-4xl mb-3">
                        <span class="category-symbol">卷</span>
                    </div>
                    <h4 class="text-xl title-font font-bold text-gray-800 mb-2">唐诗</h4>
                    <p class="text-gray-500 text-sm mb-5">盛唐气象，豪放浪漫</p>
                    <a href="app?a=list&type=tang" class="btn-more text-sm">
                        查看更多 ›
                    </a>
                </div>

                <!-- 宋词 -->
                <div class="category-card fade-up fade-up-2">
                    <div class="text-sky-400 text-4xl mb-3">
                        <span class="category-symbol">词</span>
                    </div>
                    <h4 class="text-xl title-font font-bold text-gray-800 mb-2">宋词</h4>
                    <p class="text-gray-500 text-sm mb-5">婉约豪放，各有千秋</p>
                    <a href="app?a=list&type=song" class="btn-more text-sm">
                        查看更多 ›
                    </a>
                </div>

                <!-- 元曲 -->
                <div class="category-card fade-up fade-up-3">
                    <div class="text-sky-400 text-4xl mb-3">
                        <span class="category-symbol">曲</span>
                    </div>
                    <h4 class="text-xl title-font font-bold text-gray-800 mb-2">元曲</h4>
                    <p class="text-gray-500 text-sm mb-5">质朴生动，贴近人间</p>
                    <a href="app?a=list&type=yuan" class="btn-more text-sm">
                        查看更多 ›
                    </a>
                </div>

                <!-- 全部诗词 -->
                <div class="category-card fade-up fade-up-4">
                    <div class="text-sky-400 text-4xl mb-3">
                        <span class="category-symbol">集</span>
                    </div>
                    <h4 class="text-xl title-font font-bold text-gray-800 mb-2">全部诗词</h4>
                    <p class="text-gray-500 text-sm mb-5">浏览库内全部作品</p>
                    <a href="app?a=list" class="btn-more text-sm">
                        查看更多 ›
                    </a>
                </div>
            </div>
        </section>

        <!-- 名篇推荐 -->
        <section class="max-w-6xl mx-auto px-6 pb-20 relative z-10">
            <h3 class="text-3xl title-font text-center text-sky-700 font-bold mb-3">名篇推荐</h3>
            <div class="w-24 h-1 bg-sky-300 mx-auto mb-12 rounded-full"></div>

            <div class="grid">
                <div class="poem-card">
                    <h4 class="text-lg title-font font-bold text-sky-600 mb-2"><a href="app?a=list&amp;keyword=静夜思">静夜思 · 李白</a></h4>
                    <p class="text-gray-600 leading-loose">床前明月光，疑是地上霜。</p>
                    <p class="text-gray-600 leading-loose">举头望明月，低头思故乡。</p>
                </div>
                <div class="poem-card">
                    <h4 class="text-lg title-font font-bold text-sky-600 mb-2"><a href="app?a=list&amp;keyword=水调歌头">水调歌头 · 苏轼</a></h4>
                    <p class="text-gray-600 leading-loose">明月几时有，把酒问青天。</p>
                    <p class="text-gray-600 leading-loose">但愿人长久，千里共婵娟。</p>
                </div>
            </div>
        </section>
    </main>

    <!-- 页脚 -->
    <footer class="bg-white/80 border-t border-sky-100 py-6 text-center text-gray-500 text-sm relative z-10">
        <p>诗词赏析收纳平台 © 2026 | 首页 · 分类 · 搜索 · 登录 · 管理</p>
    </footer>
</body>
</html>
