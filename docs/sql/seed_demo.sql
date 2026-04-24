USE astronomy_club;

INSERT INTO tw_article_category (category_type, name, sort_order)
SELECT 'NEWS', '社团新闻', 1
WHERE NOT EXISTS (SELECT 1 FROM tw_article_category WHERE category_type = 'NEWS' AND name = '社团新闻');

INSERT INTO tw_article_category (category_type, name, sort_order)
SELECT 'NEWS', '活动通知', 2
WHERE NOT EXISTS (SELECT 1 FROM tw_article_category WHERE category_type = 'NEWS' AND name = '活动通知');

INSERT INTO tw_article_category (category_type, name, sort_order)
SELECT 'NEWS', '天文资讯', 3
WHERE NOT EXISTS (SELECT 1 FROM tw_article_category WHERE category_type = 'NEWS' AND name = '天文资讯');

INSERT INTO tw_article_category (category_type, name, sort_order)
SELECT 'SCIENCE', '基础天文', 1
WHERE NOT EXISTS (SELECT 1 FROM tw_article_category WHERE category_type = 'SCIENCE' AND name = '基础天文');

INSERT INTO tw_article_category (category_type, name, sort_order)
SELECT 'SCIENCE', '观星技巧', 2
WHERE NOT EXISTS (SELECT 1 FROM tw_article_category WHERE category_type = 'SCIENCE' AND name = '观星技巧');

INSERT INTO tw_work_category (name, sort_order)
SELECT '天文摄影', 1
WHERE NOT EXISTS (SELECT 1 FROM tw_work_category WHERE name = '天文摄影');

INSERT INTO tw_work_category (name, sort_order)
SELECT '星轨照片', 2
WHERE NOT EXISTS (SELECT 1 FROM tw_work_category WHERE name = '星轨照片');

INSERT INTO tw_work_category (name, sort_order)
SELECT '月球行星', 3
WHERE NOT EXISTS (SELECT 1 FROM tw_work_category WHERE name = '月球行星');

INSERT INTO tw_resource_category (name, sort_order)
SELECT '入门资料', 1
WHERE NOT EXISTS (SELECT 1 FROM tw_resource_category WHERE name = '入门资料');

INSERT INTO tw_resource_category (name, sort_order)
SELECT '观星软件', 2
WHERE NOT EXISTS (SELECT 1 FROM tw_resource_category WHERE name = '观星软件');

INSERT INTO tw_banner (title, subtitle, image_url, link_url, position_code, sort_order, status)
SELECT '天问天文社', '仰望星空，探索宇宙，也认识我们自己',
       'https://images.unsplash.com/photo-1462331940025-496dfbfc7564?auto=format&fit=crop&w=1600&q=80',
       '/about', 'HOME', 1, 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM tw_banner WHERE title = '天问天文社');

INSERT INTO tw_banner (title, subtitle, image_url, link_url, position_code, sort_order, status)
SELECT '校园观星夜', '带上好奇心，在操场遇见月亮、木星与星云',
       'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1600&q=80',
       '/activities', 'HOME', 2, 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM tw_banner WHERE title = '校园观星夜');

INSERT INTO tw_site_config (config_key, config_value, description)
SELECT 'ABOUT_US',
       JSON_OBJECT(
         'heroTitle', '关于我们',
         'heroSubtitle', '以观测连接科学，以社团凝聚热爱。',
         'clubName', '天问天文社',
         'introParagraphs', JSON_ARRAY(
           '天问天文社是面向全校学生开放的天文与科学实践社团，长期组织观星、讲座、天文摄影、科普创作和器材实践活动。我们希望把看似遥远的星空，变成每一位同学都能亲自观察、记录和讨论的真实经验。',
           '社团以“仰望星空，探索宇宙，追光同行”为核心标语，重视基础学习，也鼓励成员在摄影、科普、活动策划和设备维护中找到自己的位置。'
         ),
         'stats', JSON_ARRAY(
           JSON_OBJECT('value', '2019', 'label', '成立时间'),
           JSON_OBJECT('value', '200+', 'label', '累计成员'),
           JSON_OBJECT('value', '6', 'label', '职能方向'),
           JSON_OBJECT('value', '30+', 'label', '年度活动')
         )
       ),
       '关于我们页面简介配置'
WHERE NOT EXISTS (SELECT 1 FROM tw_site_config WHERE config_key = 'ABOUT_US');

INSERT INTO tw_article (article_type, category_id, title, summary, cover_url, content, author, status, is_top, view_count, published_at)
SELECT 'NOTICE',
       (SELECT id FROM tw_article_category WHERE category_type = 'NEWS' AND name = '活动通知' LIMIT 1),
       '本周五校园观星活动报名开启',
       '本次活动将围绕月面、木星和冬季亮星展开，欢迎零基础同学参加。',
       'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=1200&q=80',
       '<h2>活动安排</h2><p>集合后由社员讲解星图使用方法，并分组使用双筒望远镜和天文望远镜进行观测。</p><p>请提前查看天气，穿着保暖衣物。</p>',
       '活动部', 'PUBLISHED', 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM tw_article WHERE title = '本周五校园观星活动报名开启');

INSERT INTO tw_article (article_type, category_id, title, summary, cover_url, content, author, status, is_top, view_count, published_at)
SELECT 'NEWS',
       (SELECT id FROM tw_article_category WHERE category_type = 'NEWS' AND name = '社团新闻' LIMIT 1),
       '天问天文社摄影交流会圆满结束',
       '社员围绕月球摄影、星轨拍摄和后期处理进行了作品分享。',
       'https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?auto=format&fit=crop&w=1200&q=80',
       '<p>交流会上，摄影部展示了近期社员作品，并介绍了三脚架、快门线和后期叠加的基础方法。</p>',
       '宣传部', 'PUBLISHED', 0, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM tw_article WHERE title = '天问天文社摄影交流会圆满结束');

INSERT INTO tw_article (article_type, category_id, title, summary, cover_url, content, author, status, is_top, view_count, published_at)
SELECT 'ASTRO_INFO',
       (SELECT id FROM tw_article_category WHERE category_type = 'NEWS' AND name = '天文资讯' LIMIT 1),
       '四月夜空观测提示',
       '近期适合观察春季星座和月球地貌，建议避开满月前后。',
       'https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?auto=format&fit=crop&w=1200&q=80',
       '<p>春季夜空中，北斗七星位置较高，是寻找大熊座、牧夫座和室女座的良好起点。</p>',
       '科普部', 'PUBLISHED', 0, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM tw_article WHERE title = '四月夜空观测提示');

INSERT INTO tw_article (article_type, category_id, title, summary, cover_url, content, author, status, is_top, view_count, published_at)
SELECT 'SCIENCE',
       (SELECT id FROM tw_article_category WHERE category_type = 'SCIENCE' AND name = '基础天文' LIMIT 1),
       '第一次观星应该看什么',
       '从月亮、亮行星和几个容易辨认的星座开始，是最稳妥的入门路线。',
       'https://images.unsplash.com/photo-1479090793912-eb9929f4fdb2?auto=format&fit=crop&w=1200&q=80',
       '<h2>推荐目标</h2><p>月亮、金星、木星、猎户座和北斗七星都适合初学者。</p>',
       '科普部', 'PUBLISHED', 0, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM tw_article WHERE title = '第一次观星应该看什么');

INSERT INTO tw_activity (title, activity_type, cover_url, summary, content, location, activity_start, activity_end, signup_start, signup_end, capacity, status, signup_enabled, public_name_mode, view_count)
SELECT '校园观星夜：月面与木星',
       'OBSERVATION',
       'https://images.unsplash.com/photo-1537420327992-d6e192287183?auto=format&fit=crop&w=1200&q=80',
       '面向全校同学的入门观星活动，提供望远镜体验和星图讲解。',
       '<p>活动包含星图识别、月面观测、木星及其伽利略卫星观测。请报名后等待审核。</p>',
       '学校操场', '2026-04-24 20:00:00', '2026-04-24 22:00:00',
       '2026-04-21 08:00:00', '2026-04-24 12:00:00',
       50, 'PUBLISHED', 1, 'MASKED', 0
WHERE NOT EXISTS (SELECT 1 FROM tw_activity WHERE title = '校园观星夜：月面与木星');

INSERT INTO tw_activity (title, activity_type, cover_url, summary, content, location, activity_start, activity_end, signup_start, signup_end, capacity, status, signup_enabled, public_name_mode, view_count)
SELECT '天文摄影入门讲座',
       'LECTURE',
       'https://images.unsplash.com/photo-1517976487492-5750f3195933?auto=format&fit=crop&w=1200&q=80',
       '从手机拍月亮到相机拍星轨，讲清楚设备、参数和后期思路。',
       '<p>讲座将介绍快门、ISO、焦距、三脚架和后期堆栈的基础概念。</p>',
       '科技楼报告厅', '2026-04-27 19:00:00', '2026-04-27 20:30:00',
       '2026-04-21 08:00:00', '2026-04-26 18:00:00',
       80, 'PUBLISHED', 1, 'NONE', 0
WHERE NOT EXISTS (SELECT 1 FROM tw_activity WHERE title = '天文摄影入门讲座');

INSERT INTO tw_recruit_batch (title, intro, start_time, end_time, status, contact_name, contact_account, qq_group, public_name_mode)
SELECT '2026 春季招新',
       '<p>天问天文社欢迎对宇宙、科学、摄影和科普感兴趣的同学加入。没有基础也没关系，我们会从星图、望远镜和基础天文知识开始。</p><p>可报名方向：活动组织、观测记录、天文摄影、科普宣传、器材管理。</p>',
       '2026-04-21 08:00:00', '2026-05-15 22:00:00',
       'PUBLISHED', '社团负责人', 'QQ 123456789', '987654321', 'MASKED'
WHERE NOT EXISTS (SELECT 1 FROM tw_recruit_batch WHERE title = '2026 春季招新');

INSERT INTO tw_team_member (name, photo_url, position_title, department_name, grade, responsibility, contact, profile, sort_order, status)
SELECT '陈同学', NULL, '社长 / 总负责人', '社长团', '2023级',
       '统筹社团年度计划、跨部门协作与校内外活动对接',
       'QQ 987654321',
       '关注观测活动体验和社团长期建设，希望让更多同学第一次认真看见星空。',
       1, 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM tw_team_member WHERE name = '陈同学' AND position_title = '社长 / 总负责人');

INSERT INTO tw_team_member (name, photo_url, position_title, department_name, grade, responsibility, contact, profile, sort_order, status)
SELECT '林同学', NULL, '副社长 / 观测负责人', '观测部', '2023级',
       '负责观测计划、望远镜使用培训和活动现场安全',
       'QQ 123456789',
       '擅长星图识别和现场观测组织，负责把复杂的观星准备拆成每个人都能参与的步骤。',
       2, 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM tw_team_member WHERE name = '林同学' AND position_title = '副社长 / 观测负责人');

INSERT INTO tw_team_member (name, photo_url, position_title, department_name, grade, responsibility, contact, profile, sort_order, status)
SELECT '周同学', NULL, '宣传负责人', '宣传部', '2024级',
       '负责活动推送、海报视觉和社团新媒体内容',
       '微信 tianwen-astro',
       '把天文活动转化成清晰、有吸引力的内容，让社团动态更容易被看见。',
       3, 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM tw_team_member WHERE name = '周同学' AND position_title = '宣传负责人');

INSERT INTO tw_work (category_id, title, author, image_url, shooting_target, shooting_time, shooting_location, equipment, software, description, status, is_recommended, sort_order)
SELECT (SELECT id FROM tw_work_category WHERE name = '天文摄影' LIMIT 1),
       '银河拱桥', '林同学',
       'https://images.unsplash.com/photo-1465101162946-4377e57745c3?auto=format&fit=crop&w=1200&q=80',
       '银河', '2026-04-10 22:30:00', '郊外观测点', '微单相机 + 三脚架', 'Lightroom',
       '一次远离城市灯光后的银河拍摄尝试。', 'PUBLISHED', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM tw_work WHERE title = '银河拱桥');

INSERT INTO tw_work (category_id, title, author, image_url, shooting_target, shooting_time, shooting_location, equipment, software, description, status, is_recommended, sort_order)
SELECT (SELECT id FROM tw_work_category WHERE name = '星轨照片' LIMIT 1),
       '北天星轨', '陈同学',
       'https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?auto=format&fit=crop&w=1200&q=80',
       '北极星附近星轨', '2026-04-12 21:20:00', '学校天台', '单反相机 + 快门线', 'StarStaX',
       '围绕北极星的星轨叠加作品。', 'PUBLISHED', 1, 2
WHERE NOT EXISTS (SELECT 1 FROM tw_work WHERE title = '北天星轨');

INSERT INTO tw_work (category_id, title, author, image_url, shooting_target, shooting_time, shooting_location, equipment, software, description, status, is_recommended, sort_order)
SELECT (SELECT id FROM tw_work_category WHERE name = '月球行星' LIMIT 1),
       '上弦月', '周同学',
       'https://images.unsplash.com/photo-1447433819943-74a20887a81e?auto=format&fit=crop&w=1200&q=80',
       '月球', '2026-04-15 20:40:00', '学校操场', '天文望远镜 + 手机支架', 'Snapseed',
       '使用手机目镜后拍摄的月面细节。', 'PUBLISHED', 1, 3
WHERE NOT EXISTS (SELECT 1 FROM tw_work WHERE title = '上弦月');

INSERT INTO tw_resource_file (category_id, title, description, file_url, file_name, file_size, file_type, download_count, status, sort_order)
SELECT (SELECT id FROM tw_resource_category WHERE name = '入门资料' LIMIT 1),
       '天文入门阅读清单', '适合新社员的第一份学习路线。',
       'https://stellarium.org/', 'astronomy-beginner-guide.html', 0, 'html', 0, 'PUBLISHED', 1
WHERE NOT EXISTS (SELECT 1 FROM tw_resource_file WHERE title = '天文入门阅读清单');

INSERT INTO tw_resource_file (category_id, title, description, file_url, file_name, file_size, file_type, download_count, status, sort_order)
SELECT (SELECT id FROM tw_resource_category WHERE name = '观星软件' LIMIT 1),
       'Stellarium 星空模拟软件', '常用免费星图软件，适合活动前规划观测目标。',
       'https://stellarium.org/', 'stellarium.html', 0, 'html', 0, 'PUBLISHED', 2
WHERE NOT EXISTS (SELECT 1 FROM tw_resource_file WHERE title = 'Stellarium 星空模拟软件');

INSERT INTO tw_message_board (nickname, contact, message_type, content, status, reply_content, replied_at)
SELECT '新同学', NULL, 'QUESTION', '没有天文基础可以加入社团吗？', 'PUBLISHED',
       '当然可以。社团活动会从基础星图、观测礼仪和望远镜使用开始。', NOW()
WHERE NOT EXISTS (SELECT 1 FROM tw_message_board WHERE nickname = '新同学' AND content = '没有天文基础可以加入社团吗？');

INSERT INTO tw_observation_log (title, observation_time, location, weather, seeing, targets, equipment, record_content, cover_url, status)
SELECT '四月月面观测记录', '2026-04-15 20:40:00', '学校操场', '晴', '良好',
       '月球、木星', '80mm 折射望远镜',
       '<p>本次观测月面阴影清晰，适合辨认第谷坑附近地貌。木星可见两颗伽利略卫星。</p>',
       'https://images.unsplash.com/photo-1543722530-d2c3201371e7?auto=format&fit=crop&w=1200&q=80',
       'PUBLISHED'
WHERE NOT EXISTS (SELECT 1 FROM tw_observation_log WHERE title = '四月月面观测记录');
