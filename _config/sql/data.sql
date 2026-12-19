-- ============================================================================
-- data.sql — DaxPay 纯净版数据脚本 | 工具 build/export-sql.mjs | 时间 2026-12-05T09:10:33.840Z
-- 来源: daxpay-dev @ 192.168.1.229:5432
-- 内容: [2] 纯净种子数据（已脱敏）  [3] 菜单种子   —— 不含表结构
-- 用法: 先执行 table.sql，再执行本文件
-- 说明: 仅内置超管 bootx / 121212 与系统种子，无任何演示商户/账号/mock 数据；生产部署后必须立即修改密码
-- 警告: 构建产物，禁止手编；改纯净口径改 build/redact-data.mjs，然后重跑脚本
-- ============================================================================

-- ============================================================================
-- [2] 纯净种子数据（白名单系统种子表 + bootx 超管，已脱敏；不含任何 mock / 演示数据）
-- ============================================================================

--
-- PostgreSQL database dump
--

-- Dumped from database version 16.14
-- Dumped by pg_dump version 18.4

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: base_area; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.base_area (code, name, city_code) VALUES ('110101', '东城区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110102', '西城区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110105', '朝阳区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110106', '丰台区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110107', '石景山区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110108', '海淀区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110109', '门头沟区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110111', '房山区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110112', '通州区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110113', '顺义区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110114', '昌平区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110115', '大兴区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110116', '怀柔区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110117', '平谷区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110118', '密云区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('110119', '延庆区', '1101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120101', '和平区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120102', '河东区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120103', '河西区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120104', '南开区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120105', '河北区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120106', '红桥区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120110', '东丽区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120111', '西青区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120112', '津南区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120113', '北辰区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120114', '武清区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120115', '宝坻区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120116', '滨海新区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120117', '宁河区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120118', '静海区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('120119', '蓟州区', '1201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130102', '长安区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130104', '桥西区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130105', '新华区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130107', '井陉矿区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130108', '裕华区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130109', '藁城区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130110', '鹿泉区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130111', '栾城区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130121', '井陉县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130123', '正定县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130125', '行唐县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130126', '灵寿县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130127', '高邑县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130128', '深泽县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130129', '赞皇县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130130', '无极县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130131', '平山县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130132', '元氏县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130133', '赵县', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130171', '石家庄高新技术产业开发区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130172', '石家庄循环化工园区', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130181', '辛集市', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130183', '晋州市', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130184', '新乐市', '1301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130202', '路南区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130203', '路北区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130204', '古冶区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130205', '开平区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130207', '丰南区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130208', '丰润区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130209', '曹妃甸区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130224', '滦南县', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130225', '乐亭县', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130227', '迁西县', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130229', '玉田县', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130271', '河北唐山芦台经济开发区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130272', '唐山市汉沽管理区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130273', '唐山高新技术产业开发区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130274', '河北唐山海港经济开发区', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130281', '遵化市', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130283', '迁安市', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130284', '滦州市', '1302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130302', '海港区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130303', '山海关区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130304', '北戴河区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130306', '抚宁区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130321', '青龙满族自治县', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130322', '昌黎县', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130324', '卢龙县', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130371', '秦皇岛市经济技术开发区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130372', '北戴河新区', '1303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130402', '邯山区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130403', '丛台区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130404', '复兴区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130406', '峰峰矿区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130407', '肥乡区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130408', '永年区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130423', '临漳县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130424', '成安县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130425', '大名县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130426', '涉县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130427', '磁县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130430', '邱县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130431', '鸡泽县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130432', '广平县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130433', '馆陶县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130434', '魏县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130435', '曲周县', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130471', '邯郸经济技术开发区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130473', '邯郸冀南新区', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130481', '武安市', '1304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130502', '襄都区', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130503', '信都区', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130505', '任泽区', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130506', '南和区', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130522', '临城县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130523', '内丘县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130524', '柏乡县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130525', '隆尧县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130528', '宁晋县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130529', '巨鹿县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130530', '新河县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130531', '广宗县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130532', '平乡县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130533', '威县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130534', '清河县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130535', '临西县', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130571', '河北邢台经济开发区', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130581', '南宫市', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130582', '沙河市', '1305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130602', '竞秀区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130606', '莲池区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130607', '满城区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130608', '清苑区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130609', '徐水区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130623', '涞水县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130624', '阜平县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130626', '定兴县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130627', '唐县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130628', '高阳县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130629', '容城县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130630', '涞源县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130631', '望都县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130632', '安新县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130633', '易县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130634', '曲阳县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130635', '蠡县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130636', '顺平县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130637', '博野县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130638', '雄县', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130671', '保定高新技术产业开发区', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130672', '保定白沟新城', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130681', '涿州市', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130682', '定州市', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130683', '安国市', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130684', '高碑店市', '1306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130702', '桥东区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130703', '桥西区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130705', '宣化区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130706', '下花园区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130708', '万全区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130709', '崇礼区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130722', '张北县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130723', '康保县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130724', '沽源县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130725', '尚义县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130726', '蔚县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130727', '阳原县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130728', '怀安县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130730', '怀来县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130731', '涿鹿县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130732', '赤城县', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130771', '张家口经济开发区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130772', '张家口市察北管理区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130773', '张家口市塞北管理区', '1307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130802', '双桥区', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130803', '双滦区', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130804', '鹰手营子矿区', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130821', '承德县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130822', '兴隆县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130824', '滦平县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130825', '隆化县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130826', '丰宁满族自治县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130827', '宽城满族自治县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130828', '围场满族蒙古族自治县', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130871', '承德高新技术产业开发区', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130881', '平泉市', '1308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130902', '新华区', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130903', '运河区', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130921', '沧县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130922', '青县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130923', '东光县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130924', '海兴县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130925', '盐山县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130926', '肃宁县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130927', '南皮县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130928', '吴桥县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130929', '献县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130930', '孟村回族自治县', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130971', '河北沧州经济开发区', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130972', '沧州高新技术产业开发区', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130973', '沧州渤海新区', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130981', '泊头市', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130982', '任丘市', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130983', '黄骅市', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('130984', '河间市', '1309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131002', '安次区', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131003', '广阳区', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131022', '固安县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131023', '永清县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131024', '香河县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131025', '大城县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131026', '文安县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131028', '大厂回族自治县', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131071', '廊坊经济技术开发区', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131081', '霸州市', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131082', '三河市', '1310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131102', '桃城区', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131103', '冀州区', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131121', '枣强县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131122', '武邑县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131123', '武强县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131124', '饶阳县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131125', '安平县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131126', '故城县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131127', '景县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131128', '阜城县', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131171', '河北衡水高新技术产业开发区', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131172', '衡水滨湖新区', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('131182', '深州市', '1311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140105', '小店区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140106', '迎泽区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140107', '杏花岭区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140108', '尖草坪区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140109', '万柏林区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140110', '晋源区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140121', '清徐县', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140122', '阳曲县', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140123', '娄烦县', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140171', '山西转型综合改革示范区', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140181', '古交市', '1401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140212', '新荣区', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140213', '平城区', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140214', '云冈区', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140215', '云州区', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140221', '阳高县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140222', '天镇县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140223', '广灵县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140224', '灵丘县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140225', '浑源县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140226', '左云县', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140271', '山西大同经济开发区', '1402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140302', '城区', '1403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140303', '矿区', '1403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140311', '郊区', '1403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140321', '平定县', '1403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140322', '盂县', '1403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140403', '潞州区', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140404', '上党区', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140405', '屯留区', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140406', '潞城区', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140423', '襄垣县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140425', '平顺县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140426', '黎城县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140427', '壶关县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140428', '长子县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140429', '武乡县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140430', '沁县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140431', '沁源县', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140471', '山西长治高新技术产业园区', '1404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140502', '城区', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140521', '沁水县', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140522', '阳城县', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140524', '陵川县', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140525', '泽州县', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140581', '高平市', '1405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140602', '朔城区', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140603', '平鲁区', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140621', '山阴县', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140622', '应县', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140623', '右玉县', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140671', '山西朔州经济开发区', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140681', '怀仁市', '1406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140702', '榆次区', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140703', '太谷区', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140721', '榆社县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140722', '左权县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140723', '和顺县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140724', '昔阳县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140725', '寿阳县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140727', '祁县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140728', '平遥县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140729', '灵石县', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140781', '介休市', '1407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140802', '盐湖区', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140821', '临猗县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140822', '万荣县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140823', '闻喜县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140824', '稷山县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140825', '新绛县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140826', '绛县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140827', '垣曲县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140828', '夏县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140829', '平陆县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140830', '芮城县', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140881', '永济市', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140882', '河津市', '1408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140902', '忻府区', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140921', '定襄县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140922', '五台县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140923', '代县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140924', '繁峙县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140925', '宁武县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140926', '静乐县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140927', '神池县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140928', '五寨县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140929', '岢岚县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140930', '河曲县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140931', '保德县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140932', '偏关县', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140971', '五台山风景名胜区', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('140981', '原平市', '1409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141002', '尧都区', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141021', '曲沃县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141022', '翼城县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141023', '襄汾县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141024', '洪洞县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141025', '古县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141026', '安泽县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141027', '浮山县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141028', '吉县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141029', '乡宁县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141030', '大宁县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141031', '隰县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141032', '永和县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141033', '蒲县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141034', '汾西县', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141081', '侯马市', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141082', '霍州市', '1410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141102', '离石区', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141121', '文水县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141122', '交城县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141123', '兴县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141124', '临县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141125', '柳林县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141126', '石楼县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141127', '岚县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141128', '方山县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141129', '中阳县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141130', '交口县', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141181', '孝义市', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('141182', '汾阳市', '1411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150102', '新城区', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150103', '回民区', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150104', '玉泉区', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150105', '赛罕区', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150121', '土默特左旗', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150122', '托克托县', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150123', '和林格尔县', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150124', '清水河县', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150125', '武川县', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150172', '呼和浩特经济技术开发区', '1501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150202', '东河区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150203', '昆都仑区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150204', '青山区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150205', '石拐区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150206', '白云鄂博矿区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150207', '九原区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150221', '土默特右旗', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150222', '固阳县', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150223', '达尔罕茂明安联合旗', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150271', '包头稀土高新技术产业开发区', '1502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150302', '海勃湾区', '1503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150303', '海南区', '1503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150304', '乌达区', '1503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150402', '红山区', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150403', '元宝山区', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150404', '松山区', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150421', '阿鲁科尔沁旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150422', '巴林左旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150423', '巴林右旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150424', '林西县', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150425', '克什克腾旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150426', '翁牛特旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150428', '喀喇沁旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150429', '宁城县', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150430', '敖汉旗', '1504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150502', '科尔沁区', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150521', '科尔沁左翼中旗', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150522', '科尔沁左翼后旗', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150523', '开鲁县', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150524', '库伦旗', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150525', '奈曼旗', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150526', '扎鲁特旗', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150571', '通辽经济技术开发区', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150581', '霍林郭勒市', '1505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150602', '东胜区', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150603', '康巴什区', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150621', '达拉特旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150622', '准格尔旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150623', '鄂托克前旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150624', '鄂托克旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150625', '杭锦旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150626', '乌审旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150627', '伊金霍洛旗', '1506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150702', '海拉尔区', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150703', '扎赉诺尔区', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150721', '阿荣旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150722', '莫力达瓦达斡尔族自治旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150723', '鄂伦春自治旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150724', '鄂温克族自治旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150725', '陈巴尔虎旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150726', '新巴尔虎左旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150727', '新巴尔虎右旗', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150781', '满洲里市', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150782', '牙克石市', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150783', '扎兰屯市', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150784', '额尔古纳市', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150785', '根河市', '1507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150802', '临河区', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150821', '五原县', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150822', '磴口县', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150823', '乌拉特前旗', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150824', '乌拉特中旗', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150825', '乌拉特后旗', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150826', '杭锦后旗', '1508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150902', '集宁区', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150921', '卓资县', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150922', '化德县', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150923', '商都县', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150924', '兴和县', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150925', '凉城县', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150926', '察哈尔右翼前旗', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150927', '察哈尔右翼中旗', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150928', '察哈尔右翼后旗', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150929', '四子王旗', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('150981', '丰镇市', '1509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152201', '乌兰浩特市', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152202', '阿尔山市', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152221', '科尔沁右翼前旗', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152222', '科尔沁右翼中旗', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152223', '扎赉特旗', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152224', '突泉县', '1522');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152501', '二连浩特市', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152502', '锡林浩特市', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152522', '阿巴嘎旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152523', '苏尼特左旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152524', '苏尼特右旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152525', '东乌珠穆沁旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152526', '西乌珠穆沁旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152527', '太仆寺旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152528', '镶黄旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152529', '正镶白旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152530', '正蓝旗', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152531', '多伦县', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152571', '乌拉盖管委会', '1525');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152921', '阿拉善左旗', '1529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152922', '阿拉善右旗', '1529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152923', '额济纳旗', '1529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('152971', '内蒙古阿拉善高新技术产业开发区', '1529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210102', '和平区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210103', '沈河区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210104', '大东区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210105', '皇姑区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210106', '铁西区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210111', '苏家屯区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210112', '浑南区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210113', '沈北新区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210114', '于洪区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210115', '辽中区', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210123', '康平县', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210124', '法库县', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210181', '新民市', '2101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210202', '中山区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210203', '西岗区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210204', '沙河口区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210211', '甘井子区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210212', '旅顺口区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210213', '金州区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210214', '普兰店区', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210224', '长海县', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210281', '瓦房店市', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210283', '庄河市', '2102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210302', '铁东区', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210303', '铁西区', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210304', '立山区', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210311', '千山区', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210321', '台安县', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210323', '岫岩满族自治县', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210381', '海城市', '2103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210402', '新抚区', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210403', '东洲区', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210404', '望花区', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210411', '顺城区', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210421', '抚顺县', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210422', '新宾满族自治县', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210423', '清原满族自治县', '2104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210502', '平山区', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210503', '溪湖区', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210504', '明山区', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210505', '南芬区', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210521', '本溪满族自治县', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210522', '桓仁满族自治县', '2105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210602', '元宝区', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210603', '振兴区', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210604', '振安区', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210624', '宽甸满族自治县', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210681', '东港市', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210682', '凤城市', '2106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210702', '古塔区', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210703', '凌河区', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210711', '太和区', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210726', '黑山县', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210727', '义县', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210781', '凌海市', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210782', '北镇市', '2107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210802', '站前区', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210803', '西市区', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210804', '鲅鱼圈区', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210811', '老边区', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210881', '盖州市', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210882', '大石桥市', '2108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210902', '海州区', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210903', '新邱区', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210904', '太平区', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210905', '清河门区', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210911', '细河区', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210921', '阜新蒙古族自治县', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('210922', '彰武县', '2109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211002', '白塔区', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211003', '文圣区', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211004', '宏伟区', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211005', '弓长岭区', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211011', '太子河区', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211021', '辽阳县', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211081', '灯塔市', '2110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211102', '双台子区', '2111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211103', '兴隆台区', '2111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211104', '大洼区', '2111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211122', '盘山县', '2111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211202', '银州区', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211204', '清河区', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211221', '铁岭县', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211223', '西丰县', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211224', '昌图县', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211281', '调兵山市', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211282', '开原市', '2112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211302', '双塔区', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211303', '龙城区', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211321', '朝阳县', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211322', '建平县', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211324', '喀喇沁左翼蒙古族自治县', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211381', '北票市', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211382', '凌源市', '2113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211402', '连山区', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211403', '龙港区', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211404', '南票区', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211421', '绥中县', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211422', '建昌县', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('211481', '兴城市', '2114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220102', '南关区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220103', '宽城区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220104', '朝阳区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220105', '二道区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220106', '绿园区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220112', '双阳区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220113', '九台区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220122', '农安县', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220171', '长春经济技术开发区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220172', '长春净月高新技术产业开发区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220173', '长春高新技术产业开发区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220174', '长春汽车经济技术开发区', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220182', '榆树市', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220183', '德惠市', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220184', '公主岭市', '2201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220202', '昌邑区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220203', '龙潭区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220204', '船营区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220211', '丰满区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220221', '永吉县', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220271', '吉林经济开发区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220272', '吉林高新技术产业开发区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220273', '吉林中国新加坡食品区', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220281', '蛟河市', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220282', '桦甸市', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220283', '舒兰市', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220284', '磐石市', '2202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220302', '铁西区', '2203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220303', '铁东区', '2203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220322', '梨树县', '2203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220323', '伊通满族自治县', '2203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220382', '双辽市', '2203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220402', '龙山区', '2204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220403', '西安区', '2204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220421', '东丰县', '2204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220422', '东辽县', '2204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220502', '东昌区', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220503', '二道江区', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220521', '通化县', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220523', '辉南县', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220524', '柳河县', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220581', '梅河口市', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220582', '集安市', '2205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220602', '浑江区', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220605', '江源区', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220621', '抚松县', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220622', '靖宇县', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220623', '长白朝鲜族自治县', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220681', '临江市', '2206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220702', '宁江区', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220721', '前郭尔罗斯蒙古族自治县', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220722', '长岭县', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220723', '乾安县', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220771', '吉林松原经济开发区', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220781', '扶余市', '2207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220802', '洮北区', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220821', '镇赉县', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220822', '通榆县', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220871', '吉林白城经济开发区', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220881', '洮南市', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('220882', '大安市', '2208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222401', '延吉市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222402', '图们市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222403', '敦化市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222404', '珲春市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222405', '龙井市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222406', '和龙市', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222424', '汪清县', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('222426', '安图县', '2224');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230102', '道里区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230103', '南岗区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230104', '道外区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230108', '平房区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230109', '松北区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230110', '香坊区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230111', '呼兰区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230112', '阿城区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230113', '双城区', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230123', '依兰县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230124', '方正县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230125', '宾县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230126', '巴彦县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230127', '木兰县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230128', '通河县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230129', '延寿县', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230183', '尚志市', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230184', '五常市', '2301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230202', '龙沙区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230203', '建华区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230204', '铁锋区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230205', '昂昂溪区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230206', '富拉尔基区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230207', '碾子山区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230208', '梅里斯达斡尔族区', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230221', '龙江县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230223', '依安县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230224', '泰来县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230225', '甘南县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230227', '富裕县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230229', '克山县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230230', '克东县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230231', '拜泉县', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230281', '讷河市', '2302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230302', '鸡冠区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230303', '恒山区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230304', '滴道区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230305', '梨树区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230306', '城子河区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230307', '麻山区', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230321', '鸡东县', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230381', '虎林市', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230382', '密山市', '2303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230402', '向阳区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230403', '工农区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230404', '南山区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230405', '兴安区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230406', '东山区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230407', '兴山区', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230421', '萝北县', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230422', '绥滨县', '2304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230502', '尖山区', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230503', '岭东区', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230505', '四方台区', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230506', '宝山区', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230521', '集贤县', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230522', '友谊县', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230523', '宝清县', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230524', '饶河县', '2305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230602', '萨尔图区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230603', '龙凤区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230604', '让胡路区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230605', '红岗区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230606', '大同区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230621', '肇州县', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230622', '肇源县', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230623', '林甸县', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230624', '杜尔伯特蒙古族自治县', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230671', '大庆高新技术产业开发区', '2306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230717', '伊美区', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230718', '乌翠区', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230719', '友好区', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230722', '嘉荫县', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230723', '汤旺县', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230724', '丰林县', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230725', '大箐山县', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230726', '南岔县', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230751', '金林区', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230781', '铁力市', '2307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230803', '向阳区', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230804', '前进区', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230805', '东风区', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230811', '郊区', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230822', '桦南县', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230826', '桦川县', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230828', '汤原县', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230881', '同江市', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230882', '富锦市', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230883', '抚远市', '2308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230902', '新兴区', '2309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230903', '桃山区', '2309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230904', '茄子河区', '2309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('230921', '勃利县', '2309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231002', '东安区', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231003', '阳明区', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231004', '爱民区', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231005', '西安区', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231025', '林口县', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231071', '牡丹江经济技术开发区', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231081', '绥芬河市', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231083', '海林市', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231084', '宁安市', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231085', '穆棱市', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231086', '东宁市', '2310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231102', '爱辉区', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231123', '逊克县', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231124', '孙吴县', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231181', '北安市', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231182', '五大连池市', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231183', '嫩江市', '2311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231202', '北林区', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231221', '望奎县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231222', '兰西县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231223', '青冈县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231224', '庆安县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231225', '明水县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231226', '绥棱县', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231281', '安达市', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231282', '肇东市', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('231283', '海伦市', '2312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232701', '漠河市', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232721', '呼玛县', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232722', '塔河县', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232761', '加格达奇区', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232762', '松岭区', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232763', '新林区', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('232764', '呼中区', '2327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310101', '黄浦区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310104', '徐汇区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310105', '长宁区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310106', '静安区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310107', '普陀区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310109', '虹口区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310110', '杨浦区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310112', '闵行区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310113', '宝山区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310114', '嘉定区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310115', '浦东新区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310116', '金山区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310117', '松江区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310118', '青浦区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310120', '奉贤区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('310151', '崇明区', '3101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320102', '玄武区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320104', '秦淮区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320105', '建邺区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320106', '鼓楼区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320111', '浦口区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320113', '栖霞区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320114', '雨花台区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320115', '江宁区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320116', '六合区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320117', '溧水区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320118', '高淳区', '3201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320205', '锡山区', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320206', '惠山区', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320211', '滨湖区', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320213', '梁溪区', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320214', '新吴区', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320281', '江阴市', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320282', '宜兴市', '3202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320302', '鼓楼区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320303', '云龙区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320305', '贾汪区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320311', '泉山区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320312', '铜山区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320321', '丰县', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320322', '沛县', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320324', '睢宁县', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320371', '徐州经济技术开发区', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320381', '新沂市', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320382', '邳州市', '3203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320402', '天宁区', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320404', '钟楼区', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320411', '新北区', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320412', '武进区', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320413', '金坛区', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320481', '溧阳市', '3204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320505', '虎丘区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320506', '吴中区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320507', '相城区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320508', '姑苏区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320509', '吴江区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320571', '苏州工业园区', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320581', '常熟市', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320582', '张家港市', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320583', '昆山市', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320585', '太仓市', '3205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320612', '通州区', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320613', '崇川区', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320614', '海门区', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320623', '如东县', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320671', '南通经济技术开发区', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320681', '启东市', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320682', '如皋市', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320685', '海安市', '3206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320703', '连云区', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320706', '海州区', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320707', '赣榆区', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320722', '东海县', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320723', '灌云县', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320724', '灌南县', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320771', '连云港经济技术开发区', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320772', '连云港高新技术产业开发区', '3207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320803', '淮安区', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320804', '淮阴区', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320812', '清江浦区', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320813', '洪泽区', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320826', '涟水县', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320830', '盱眙县', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320831', '金湖县', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320871', '淮安经济技术开发区', '3208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320902', '亭湖区', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320903', '盐都区', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320904', '大丰区', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320921', '响水县', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320922', '滨海县', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320923', '阜宁县', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320924', '射阳县', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320925', '建湖县', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320971', '盐城经济技术开发区', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('320981', '东台市', '3209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321002', '广陵区', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321003', '邗江区', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321012', '江都区', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321023', '宝应县', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321071', '扬州经济技术开发区', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321081', '仪征市', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321084', '高邮市', '3210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321102', '京口区', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321111', '润州区', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321112', '丹徒区', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321171', '镇江新区', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321181', '丹阳市', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321182', '扬中市', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321183', '句容市', '3211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321202', '海陵区', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321203', '高港区', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321204', '姜堰区', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321271', '泰州医药高新技术产业开发区', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321281', '兴化市', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321282', '靖江市', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321283', '泰兴市', '3212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321302', '宿城区', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321311', '宿豫区', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321322', '沭阳县', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321323', '泗阳县', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321324', '泗洪县', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('321371', '宿迁经济技术开发区', '3213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330102', '上城区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330105', '拱墅区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330106', '西湖区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330108', '滨江区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330109', '萧山区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330110', '余杭区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330111', '富阳区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330112', '临安区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330113', '临平区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330114', '钱塘区', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330122', '桐庐县', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330127', '淳安县', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330182', '建德市', '3301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330203', '海曙区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330205', '江北区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330206', '北仑区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330211', '镇海区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330212', '鄞州区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330213', '奉化区', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330225', '象山县', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330226', '宁海县', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330281', '余姚市', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330282', '慈溪市', '3302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330302', '鹿城区', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330303', '龙湾区', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330304', '瓯海区', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330305', '洞头区', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330324', '永嘉县', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330326', '平阳县', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330327', '苍南县', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330328', '文成县', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330329', '泰顺县', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330381', '瑞安市', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330382', '乐清市', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330383', '龙港市', '3303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330402', '南湖区', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330411', '秀洲区', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330421', '嘉善县', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330424', '海盐县', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330481', '海宁市', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330482', '平湖市', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330483', '桐乡市', '3304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330502', '吴兴区', '3305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330503', '南浔区', '3305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330521', '德清县', '3305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330522', '长兴县', '3305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330523', '安吉县', '3305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330602', '越城区', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330603', '柯桥区', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330604', '上虞区', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330624', '新昌县', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330681', '诸暨市', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330683', '嵊州市', '3306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330702', '婺城区', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330703', '金东区', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330723', '武义县', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330726', '浦江县', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330727', '磐安县', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330781', '兰溪市', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330782', '义乌市', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330783', '东阳市', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330784', '永康市', '3307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330802', '柯城区', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330803', '衢江区', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330822', '常山县', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330824', '开化县', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330825', '龙游县', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330881', '江山市', '3308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330902', '定海区', '3309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330903', '普陀区', '3309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330921', '岱山县', '3309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('330922', '嵊泗县', '3309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331002', '椒江区', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331003', '黄岩区', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331004', '路桥区', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331022', '三门县', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331023', '天台县', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331024', '仙居县', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331081', '温岭市', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331082', '临海市', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331083', '玉环市', '3310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331102', '莲都区', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331121', '青田县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331122', '缙云县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331123', '遂昌县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331124', '松阳县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331125', '云和县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331126', '庆元县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331127', '景宁畲族自治县', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('331181', '龙泉市', '3311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340102', '瑶海区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340103', '庐阳区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340104', '蜀山区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340111', '包河区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340121', '长丰县', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340122', '肥东县', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340123', '肥西县', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340124', '庐江县', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340171', '合肥高新技术产业开发区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340172', '合肥经济技术开发区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340173', '合肥新站高新技术产业开发区', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340181', '巢湖市', '3401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340202', '镜湖区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340207', '鸠江区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340209', '弋江区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340210', '湾沚区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340212', '繁昌区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340223', '南陵县', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340271', '芜湖经济技术开发区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340272', '安徽芜湖三山经济开发区', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340281', '无为市', '3402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340302', '龙子湖区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340303', '蚌山区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340304', '禹会区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340311', '淮上区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340321', '怀远县', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340322', '五河县', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340323', '固镇县', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340371', '蚌埠市高新技术开发区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340372', '蚌埠市经济开发区', '3403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340402', '大通区', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340403', '田家庵区', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340404', '谢家集区', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340405', '八公山区', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340406', '潘集区', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340421', '凤台县', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340422', '寿县', '3404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340503', '花山区', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340504', '雨山区', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340506', '博望区', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340521', '当涂县', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340522', '含山县', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340523', '和县', '3405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340602', '杜集区', '3406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340603', '相山区', '3406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340604', '烈山区', '3406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340621', '濉溪县', '3406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340705', '铜官区', '3407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340706', '义安区', '3407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340711', '郊区', '3407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340722', '枞阳县', '3407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340802', '迎江区', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340803', '大观区', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340811', '宜秀区', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340822', '怀宁县', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340825', '太湖县', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340826', '宿松县', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340827', '望江县', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340828', '岳西县', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340871', '安徽安庆经济开发区', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340881', '桐城市', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('340882', '潜山市', '3408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341002', '屯溪区', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341003', '黄山区', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341004', '徽州区', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341021', '歙县', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341022', '休宁县', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341023', '黟县', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341024', '祁门县', '3410');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341102', '琅琊区', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341103', '南谯区', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341122', '来安县', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341124', '全椒县', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341125', '定远县', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341126', '凤阳县', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341171', '中新苏滁高新技术产业开发区', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341172', '滁州经济技术开发区', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341181', '天长市', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341182', '明光市', '3411');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341202', '颍州区', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341203', '颍东区', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341204', '颍泉区', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341221', '临泉县', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341222', '太和县', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341225', '阜南县', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341226', '颍上县', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341271', '阜阳合肥现代产业园区', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341272', '阜阳经济技术开发区', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341282', '界首市', '3412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341302', '埇桥区', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341321', '砀山县', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341322', '萧县', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341323', '灵璧县', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341324', '泗县', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341371', '宿州马鞍山现代产业园区', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341372', '宿州经济技术开发区', '3413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341502', '金安区', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341503', '裕安区', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341504', '叶集区', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341522', '霍邱县', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341523', '舒城县', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341524', '金寨县', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341525', '霍山县', '3415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341602', '谯城区', '3416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341621', '涡阳县', '3416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341622', '蒙城县', '3416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341623', '利辛县', '3416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341702', '贵池区', '3417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341721', '东至县', '3417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341722', '石台县', '3417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341723', '青阳县', '3417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341802', '宣州区', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341821', '郎溪县', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341823', '泾县', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341824', '绩溪县', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341825', '旌德县', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341871', '宣城市经济开发区', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341881', '宁国市', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('341882', '广德市', '3418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350102', '鼓楼区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350103', '台江区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350104', '仓山区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350105', '马尾区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350111', '晋安区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350112', '长乐区', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350121', '闽侯县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350122', '连江县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350123', '罗源县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350124', '闽清县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350125', '永泰县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350128', '平潭县', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350181', '福清市', '3501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350203', '思明区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350205', '海沧区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350206', '湖里区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350211', '集美区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350212', '同安区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350213', '翔安区', '3502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350302', '城厢区', '3503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350303', '涵江区', '3503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350304', '荔城区', '3503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350305', '秀屿区', '3503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350322', '仙游县', '3503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350404', '三元区', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350405', '沙县区', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350421', '明溪县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350423', '清流县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350424', '宁化县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350425', '大田县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350426', '尤溪县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350428', '将乐县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350429', '泰宁县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350430', '建宁县', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350481', '永安市', '3504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350502', '鲤城区', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350503', '丰泽区', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350504', '洛江区', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350505', '泉港区', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350521', '惠安县', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350524', '安溪县', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350525', '永春县', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350526', '德化县', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350527', '金门县', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350581', '石狮市', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350582', '晋江市', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350583', '南安市', '3505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350602', '芗城区', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350603', '龙文区', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350604', '龙海区', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350605', '长泰区', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350622', '云霄县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350623', '漳浦县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350624', '诏安县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350626', '东山县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350627', '南靖县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350628', '平和县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350629', '华安县', '3506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350702', '延平区', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350703', '建阳区', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350721', '顺昌县', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350722', '浦城县', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350723', '光泽县', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350724', '松溪县', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350725', '政和县', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350781', '邵武市', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350782', '武夷山市', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350783', '建瓯市', '3507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350802', '新罗区', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350803', '永定区', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350821', '长汀县', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350823', '上杭县', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350824', '武平县', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350825', '连城县', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350881', '漳平市', '3508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350902', '蕉城区', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350921', '霞浦县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350922', '古田县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350923', '屏南县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350924', '寿宁县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350925', '周宁县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350926', '柘荣县', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350981', '福安市', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('350982', '福鼎市', '3509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360102', '东湖区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360103', '西湖区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360104', '青云谱区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360111', '青山湖区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360112', '新建区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360113', '红谷滩区', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360121', '南昌县', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360123', '安义县', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360124', '进贤县', '3601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360202', '昌江区', '3602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360203', '珠山区', '3602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360222', '浮梁县', '3602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360281', '乐平市', '3602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360302', '安源区', '3603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360313', '湘东区', '3603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360321', '莲花县', '3603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360322', '上栗县', '3603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360323', '芦溪县', '3603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360402', '濂溪区', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360403', '浔阳区', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360404', '柴桑区', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360423', '武宁县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360424', '修水县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360425', '永修县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360426', '德安县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360428', '都昌县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360429', '湖口县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360430', '彭泽县', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360481', '瑞昌市', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360482', '共青城市', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360483', '庐山市', '3604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360502', '渝水区', '3605');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360521', '分宜县', '3605');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360602', '月湖区', '3606');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360603', '余江区', '3606');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360681', '贵溪市', '3606');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360702', '章贡区', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360703', '南康区', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360704', '赣县区', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360722', '信丰县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360723', '大余县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360724', '上犹县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360725', '崇义县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360726', '安远县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360728', '定南县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360729', '全南县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360730', '宁都县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360731', '于都县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360732', '兴国县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360733', '会昌县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360734', '寻乌县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360735', '石城县', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360781', '瑞金市', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360783', '龙南市', '3607');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360802', '吉州区', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360803', '青原区', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360821', '吉安县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360822', '吉水县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360823', '峡江县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360824', '新干县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360825', '永丰县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360826', '泰和县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360827', '遂川县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360828', '万安县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360829', '安福县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360830', '永新县', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360881', '井冈山市', '3608');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360902', '袁州区', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360921', '奉新县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360922', '万载县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360923', '上高县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360924', '宜丰县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360925', '靖安县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360926', '铜鼓县', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360981', '丰城市', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360982', '樟树市', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('360983', '高安市', '3609');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361002', '临川区', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361003', '东乡区', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361021', '南城县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361022', '黎川县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361023', '南丰县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361024', '崇仁县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361025', '乐安县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361026', '宜黄县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361027', '金溪县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361028', '资溪县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361030', '广昌县', '3610');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361102', '信州区', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361103', '广丰区', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361104', '广信区', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361123', '玉山县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361124', '铅山县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361125', '横峰县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361126', '弋阳县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361127', '余干县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361128', '鄱阳县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361129', '万年县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361130', '婺源县', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('361181', '德兴市', '3611');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370102', '历下区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370103', '市中区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370104', '槐荫区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370105', '天桥区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370112', '历城区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370113', '长清区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370114', '章丘区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370115', '济阳区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370116', '莱芜区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370117', '钢城区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370124', '平阴县', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370126', '商河县', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370171', '济南高新技术产业开发区', '3701');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370202', '市南区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370203', '市北区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370211', '黄岛区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370212', '崂山区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370213', '李沧区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370214', '城阳区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370215', '即墨区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370271', '青岛高新技术产业开发区', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370281', '胶州市', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370283', '平度市', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370285', '莱西市', '3702');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370302', '淄川区', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370303', '张店区', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370304', '博山区', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370305', '临淄区', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370306', '周村区', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370321', '桓台县', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370322', '高青县', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370323', '沂源县', '3703');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370402', '市中区', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370403', '薛城区', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370404', '峄城区', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370405', '台儿庄区', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370406', '山亭区', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370481', '滕州市', '3704');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370502', '东营区', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370503', '河口区', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370505', '垦利区', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370522', '利津县', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370523', '广饶县', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370571', '东营经济技术开发区', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370572', '东营港经济开发区', '3705');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370602', '芝罘区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370611', '福山区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370612', '牟平区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370613', '莱山区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370614', '蓬莱区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370671', '烟台高新技术产业开发区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370672', '烟台经济技术开发区', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370681', '龙口市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370682', '莱阳市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370683', '莱州市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370685', '招远市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370686', '栖霞市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370687', '海阳市', '3706');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370702', '潍城区', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370703', '寒亭区', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370704', '坊子区', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370705', '奎文区', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370724', '临朐县', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370725', '昌乐县', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370772', '潍坊滨海经济技术开发区', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370781', '青州市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370782', '诸城市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370783', '寿光市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370784', '安丘市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370785', '高密市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370786', '昌邑市', '3707');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370811', '任城区', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370812', '兖州区', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370826', '微山县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370827', '鱼台县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370828', '金乡县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370829', '嘉祥县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370830', '汶上县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370831', '泗水县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370832', '梁山县', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370871', '济宁高新技术产业开发区', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370881', '曲阜市', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370883', '邹城市', '3708');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370902', '泰山区', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370911', '岱岳区', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370921', '宁阳县', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370923', '东平县', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370982', '新泰市', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('370983', '肥城市', '3709');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371002', '环翠区', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371003', '文登区', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371071', '威海火炬高技术产业开发区', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371072', '威海经济技术开发区', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371073', '威海临港经济技术开发区', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371082', '荣成市', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371083', '乳山市', '3710');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371102', '东港区', '3711');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371103', '岚山区', '3711');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371121', '五莲县', '3711');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371122', '莒县', '3711');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371171', '日照经济技术开发区', '3711');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371302', '兰山区', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371311', '罗庄区', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371312', '河东区', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371321', '沂南县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371322', '郯城县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371323', '沂水县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371324', '兰陵县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371325', '费县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371326', '平邑县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371327', '莒南县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371328', '蒙阴县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371329', '临沭县', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371371', '临沂高新技术产业开发区', '3713');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371402', '德城区', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371403', '陵城区', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371422', '宁津县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371423', '庆云县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371424', '临邑县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371425', '齐河县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371426', '平原县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371427', '夏津县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371428', '武城县', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371471', '德州天衢新区', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371481', '乐陵市', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371482', '禹城市', '3714');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371502', '东昌府区', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371503', '茌平区', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371521', '阳谷县', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371522', '莘县', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371524', '东阿县', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371525', '冠县', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371526', '高唐县', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371581', '临清市', '3715');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371602', '滨城区', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371603', '沾化区', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371621', '惠民县', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371622', '阳信县', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371623', '无棣县', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371625', '博兴县', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371681', '邹平市', '3716');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371702', '牡丹区', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371703', '定陶区', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371721', '曹县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371722', '单县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371723', '成武县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371724', '巨野县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371725', '郓城县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371726', '鄄城县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371728', '东明县', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371771', '菏泽经济技术开发区', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('371772', '菏泽高新技术开发区', '3717');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410102', '中原区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410103', '二七区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410104', '管城回族区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410105', '金水区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410106', '上街区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410108', '惠济区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410122', '中牟县', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410171', '郑州经济技术开发区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410172', '郑州高新技术产业开发区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410173', '郑州航空港经济综合实验区', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410181', '巩义市', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410182', '荥阳市', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410183', '新密市', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410184', '新郑市', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410185', '登封市', '4101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410202', '龙亭区', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410203', '顺河回族区', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410204', '鼓楼区', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410205', '禹王台区', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410212', '祥符区', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410221', '杞县', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410222', '通许县', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410223', '尉氏县', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410225', '兰考县', '4102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410302', '老城区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410303', '西工区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410304', '瀍河回族区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410305', '涧西区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410307', '偃师区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410308', '孟津区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410311', '洛龙区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410323', '新安县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410324', '栾川县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410325', '嵩县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410326', '汝阳县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410327', '宜阳县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410328', '洛宁县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410329', '伊川县', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410371', '洛阳高新技术产业开发区', '4103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410402', '新华区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410403', '卫东区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410404', '石龙区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410411', '湛河区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410421', '宝丰县', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410422', '叶县', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410423', '鲁山县', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410425', '郏县', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410471', '平顶山高新技术产业开发区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410472', '平顶山市城乡一体化示范区', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410481', '舞钢市', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410482', '汝州市', '4104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410502', '文峰区', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410503', '北关区', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410505', '殷都区', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410506', '龙安区', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410522', '安阳县', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410523', '汤阴县', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410526', '滑县', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410527', '内黄县', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410571', '安阳高新技术产业开发区', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410581', '林州市', '4105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410602', '鹤山区', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410603', '山城区', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410611', '淇滨区', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410621', '浚县', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410622', '淇县', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410671', '鹤壁经济技术开发区', '4106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410702', '红旗区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410703', '卫滨区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410704', '凤泉区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410711', '牧野区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410721', '新乡县', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410724', '获嘉县', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410725', '原阳县', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410726', '延津县', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410727', '封丘县', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410771', '新乡高新技术产业开发区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410772', '新乡经济技术开发区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410773', '新乡市平原城乡一体化示范区', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410781', '卫辉市', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410782', '辉县市', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410783', '长垣市', '4107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410802', '解放区', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410803', '中站区', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410804', '马村区', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410811', '山阳区', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410821', '修武县', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410822', '博爱县', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410823', '武陟县', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410825', '温县', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410871', '焦作城乡一体化示范区', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410882', '沁阳市', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410883', '孟州市', '4108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410902', '华龙区', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410922', '清丰县', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410923', '南乐县', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410926', '范县', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410927', '台前县', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410928', '濮阳县', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410971', '河南濮阳工业园区', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('410972', '濮阳经济技术开发区', '4109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411002', '魏都区', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411003', '建安区', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411024', '鄢陵县', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411025', '襄城县', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411071', '许昌经济技术开发区', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411081', '禹州市', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411082', '长葛市', '4110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411102', '源汇区', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411103', '郾城区', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411104', '召陵区', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411121', '舞阳县', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411122', '临颍县', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411171', '漯河经济技术开发区', '4111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411202', '湖滨区', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411203', '陕州区', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411221', '渑池县', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411224', '卢氏县', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411271', '河南三门峡经济开发区', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411281', '义马市', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411282', '灵宝市', '4112');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411302', '宛城区', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411303', '卧龙区', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411321', '南召县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411322', '方城县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411323', '西峡县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411324', '镇平县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411325', '内乡县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411326', '淅川县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411327', '社旗县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411328', '唐河县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411329', '新野县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411330', '桐柏县', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411371', '南阳高新技术产业开发区', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411372', '南阳市城乡一体化示范区', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411381', '邓州市', '4113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411402', '梁园区', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411403', '睢阳区', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411421', '民权县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411422', '睢县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411423', '宁陵县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411424', '柘城县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411425', '虞城县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411426', '夏邑县', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411471', '豫东综合物流产业聚集区', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411472', '河南商丘经济开发区', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411481', '永城市', '4114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411502', '浉河区', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411503', '平桥区', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411521', '罗山县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411522', '光山县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411523', '新县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411524', '商城县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411525', '固始县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411526', '潢川县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411527', '淮滨县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411528', '息县', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411571', '信阳高新技术产业开发区', '4115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411602', '川汇区', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411603', '淮阳区', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411621', '扶沟县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411622', '西华县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411623', '商水县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411624', '沈丘县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411625', '郸城县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411627', '太康县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411628', '鹿邑县', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411671', '河南周口经济开发区', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411681', '项城市', '4116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411702', '驿城区', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411721', '西平县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411722', '上蔡县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411723', '平舆县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411724', '正阳县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411725', '确山县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411726', '泌阳县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411727', '汝南县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411728', '遂平县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411729', '新蔡县', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('411771', '河南驻马店经济开发区', '4117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('419001', '济源市', '4190');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420102', '江岸区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420103', '江汉区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420104', '硚口区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420105', '汉阳区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420106', '武昌区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420107', '青山区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420111', '洪山区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420112', '东西湖区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420113', '汉南区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420114', '蔡甸区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420115', '江夏区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420116', '黄陂区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420117', '新洲区', '4201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420202', '黄石港区', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420203', '西塞山区', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420204', '下陆区', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420205', '铁山区', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420222', '阳新县', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420281', '大冶市', '4202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420302', '茅箭区', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420303', '张湾区', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420304', '郧阳区', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420322', '郧西县', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420323', '竹山县', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420324', '竹溪县', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420325', '房县', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420381', '丹江口市', '4203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420502', '西陵区', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420503', '伍家岗区', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420504', '点军区', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420505', '猇亭区', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420506', '夷陵区', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420525', '远安县', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420526', '兴山县', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420527', '秭归县', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420528', '长阳土家族自治县', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420529', '五峰土家族自治县', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420581', '宜都市', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420582', '当阳市', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420583', '枝江市', '4205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420602', '襄城区', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420606', '樊城区', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420607', '襄州区', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420624', '南漳县', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420625', '谷城县', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420626', '保康县', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420682', '老河口市', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420683', '枣阳市', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420684', '宜城市', '4206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420702', '梁子湖区', '4207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420703', '华容区', '4207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420704', '鄂城区', '4207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420802', '东宝区', '4208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420804', '掇刀区', '4208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420822', '沙洋县', '4208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420881', '钟祥市', '4208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420882', '京山市', '4208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420902', '孝南区', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420921', '孝昌县', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420922', '大悟县', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420923', '云梦县', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420981', '应城市', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420982', '安陆市', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('420984', '汉川市', '4209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421002', '沙市区', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421003', '荆州区', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421022', '公安县', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421024', '江陵县', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421071', '荆州经济技术开发区', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421081', '石首市', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421083', '洪湖市', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421087', '松滋市', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421088', '监利市', '4210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421102', '黄州区', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421121', '团风县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421122', '红安县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421123', '罗田县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421124', '英山县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421125', '浠水县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421126', '蕲春县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421127', '黄梅县', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421171', '龙感湖管理区', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421181', '麻城市', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421182', '武穴市', '4211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421202', '咸安区', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421221', '嘉鱼县', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421222', '通城县', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421223', '崇阳县', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421224', '通山县', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421281', '赤壁市', '4212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421303', '曾都区', '4213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421321', '随县', '4213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('421381', '广水市', '4213');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422801', '恩施市', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422802', '利川市', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422822', '建始县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422823', '巴东县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422825', '宣恩县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422826', '咸丰县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422827', '来凤县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('422828', '鹤峰县', '4228');
INSERT INTO public.base_area (code, name, city_code) VALUES ('429004', '仙桃市', '4290');
INSERT INTO public.base_area (code, name, city_code) VALUES ('429005', '潜江市', '4290');
INSERT INTO public.base_area (code, name, city_code) VALUES ('429006', '天门市', '4290');
INSERT INTO public.base_area (code, name, city_code) VALUES ('429021', '神农架林区', '4290');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430102', '芙蓉区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430103', '天心区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430104', '岳麓区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430105', '开福区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430111', '雨花区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430112', '望城区', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430121', '长沙县', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430181', '浏阳市', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430182', '宁乡市', '4301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430202', '荷塘区', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430203', '芦淞区', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430204', '石峰区', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430211', '天元区', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430212', '渌口区', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430223', '攸县', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430224', '茶陵县', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430225', '炎陵县', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430281', '醴陵市', '4302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430302', '雨湖区', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430304', '岳塘区', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430321', '湘潭县', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430371', '湖南湘潭高新技术产业园区', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430372', '湘潭昭山示范区', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430373', '湘潭九华示范区', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430381', '湘乡市', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430382', '韶山市', '4303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430405', '珠晖区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430406', '雁峰区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430407', '石鼓区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430408', '蒸湘区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430412', '南岳区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430421', '衡阳县', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430422', '衡南县', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430423', '衡山县', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430424', '衡东县', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430426', '祁东县', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430471', '衡阳综合保税区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430472', '湖南衡阳高新技术产业园区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430473', '湖南衡阳松木经济开发区', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430481', '耒阳市', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430482', '常宁市', '4304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430502', '双清区', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430503', '大祥区', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430511', '北塔区', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430522', '新邵县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430523', '邵阳县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430524', '隆回县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430525', '洞口县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430527', '绥宁县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430528', '新宁县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430529', '城步苗族自治县', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430581', '武冈市', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430582', '邵东市', '4305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430602', '岳阳楼区', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430603', '云溪区', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430611', '君山区', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430621', '岳阳县', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430623', '华容县', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430624', '湘阴县', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430626', '平江县', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430671', '岳阳市屈原管理区', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430681', '汨罗市', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430682', '临湘市', '4306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430702', '武陵区', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430703', '鼎城区', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430721', '安乡县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430722', '汉寿县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430723', '澧县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430724', '临澧县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430725', '桃源县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430726', '石门县', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430771', '常德市西洞庭管理区', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430781', '津市市', '4307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430802', '永定区', '4308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430811', '武陵源区', '4308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430821', '慈利县', '4308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430822', '桑植县', '4308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430902', '资阳区', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430903', '赫山区', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430921', '南县', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430922', '桃江县', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430923', '安化县', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430971', '益阳市大通湖管理区', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430972', '湖南益阳高新技术产业园区', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('430981', '沅江市', '4309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431002', '北湖区', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431003', '苏仙区', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431021', '桂阳县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431022', '宜章县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431023', '永兴县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431024', '嘉禾县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431025', '临武县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431026', '汝城县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431027', '桂东县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431028', '安仁县', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431081', '资兴市', '4310');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431102', '零陵区', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431103', '冷水滩区', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431122', '东安县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431123', '双牌县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431124', '道县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431125', '江永县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431126', '宁远县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431127', '蓝山县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431128', '新田县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431129', '江华瑶族自治县', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431171', '永州经济技术开发区', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431173', '永州市回龙圩管理区', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431181', '祁阳市', '4311');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431202', '鹤城区', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431221', '中方县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431222', '沅陵县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431223', '辰溪县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431224', '溆浦县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431225', '会同县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431226', '麻阳苗族自治县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431227', '新晃侗族自治县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431228', '芷江侗族自治县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431229', '靖州苗族侗族自治县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431230', '通道侗族自治县', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431271', '怀化市洪江管理区', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431281', '洪江市', '4312');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431302', '娄星区', '4313');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431321', '双峰县', '4313');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431322', '新化县', '4313');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431381', '冷水江市', '4313');
INSERT INTO public.base_area (code, name, city_code) VALUES ('431382', '涟源市', '4313');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433101', '吉首市', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433122', '泸溪县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433123', '凤凰县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433124', '花垣县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433125', '保靖县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433126', '古丈县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433127', '永顺县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('433130', '龙山县', '4331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440103', '荔湾区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440104', '越秀区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440105', '海珠区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440106', '天河区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440111', '白云区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440112', '黄埔区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440113', '番禺区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440114', '花都区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440115', '南沙区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440117', '从化区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440118', '增城区', '4401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440203', '武江区', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440204', '浈江区', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440205', '曲江区', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440222', '始兴县', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440224', '仁化县', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440229', '翁源县', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440232', '乳源瑶族自治县', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440233', '新丰县', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440281', '乐昌市', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440282', '南雄市', '4402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440303', '罗湖区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440304', '福田区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440305', '南山区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440306', '宝安区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440307', '龙岗区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440308', '盐田区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440309', '龙华区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440310', '坪山区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440311', '光明区', '4403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440402', '香洲区', '4404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440403', '斗门区', '4404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440404', '金湾区', '4404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440507', '龙湖区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440511', '金平区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440512', '濠江区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440513', '潮阳区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440514', '潮南区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440515', '澄海区', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440523', '南澳县', '4405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440604', '禅城区', '4406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440605', '南海区', '4406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440606', '顺德区', '4406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440607', '三水区', '4406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440608', '高明区', '4406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440703', '蓬江区', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440704', '江海区', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440705', '新会区', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440781', '台山市', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440783', '开平市', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440784', '鹤山市', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440785', '恩平市', '4407');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440802', '赤坎区', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440803', '霞山区', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440804', '坡头区', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440811', '麻章区', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440823', '遂溪县', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440825', '徐闻县', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440881', '廉江市', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440882', '雷州市', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440883', '吴川市', '4408');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440902', '茂南区', '4409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440904', '电白区', '4409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440981', '高州市', '4409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440982', '化州市', '4409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('440983', '信宜市', '4409');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441202', '端州区', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441203', '鼎湖区', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441204', '高要区', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441223', '广宁县', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441224', '怀集县', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441225', '封开县', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441226', '德庆县', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441284', '四会市', '4412');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441302', '惠城区', '4413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441303', '惠阳区', '4413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441322', '博罗县', '4413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441323', '惠东县', '4413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441324', '龙门县', '4413');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441402', '梅江区', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441403', '梅县区', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441422', '大埔县', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441423', '丰顺县', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441424', '五华县', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441426', '平远县', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441427', '蕉岭县', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441481', '兴宁市', '4414');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441502', '城区', '4415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441521', '海丰县', '4415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441523', '陆河县', '4415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441581', '陆丰市', '4415');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441602', '源城区', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441621', '紫金县', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441622', '龙川县', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441623', '连平县', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441624', '和平县', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441625', '东源县', '4416');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441702', '江城区', '4417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441704', '阳东区', '4417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441721', '阳西县', '4417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441781', '阳春市', '4417');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441802', '清城区', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441803', '清新区', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441821', '佛冈县', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441823', '阳山县', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441825', '连山壮族瑶族自治县', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441826', '连南瑶族自治县', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441881', '英德市', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441882', '连州市', '4418');
INSERT INTO public.base_area (code, name, city_code) VALUES ('441900', '东莞市', '4419');
INSERT INTO public.base_area (code, name, city_code) VALUES ('442000', '中山市', '4420');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445102', '湘桥区', '4451');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445103', '潮安区', '4451');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445122', '饶平县', '4451');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445202', '榕城区', '4452');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445203', '揭东区', '4452');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445222', '揭西县', '4452');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445224', '惠来县', '4452');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445281', '普宁市', '4452');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445302', '云城区', '4453');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445303', '云安区', '4453');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445321', '新兴县', '4453');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445322', '郁南县', '4453');
INSERT INTO public.base_area (code, name, city_code) VALUES ('445381', '罗定市', '4453');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450102', '兴宁区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450103', '青秀区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450105', '江南区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450107', '西乡塘区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450108', '良庆区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450109', '邕宁区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450110', '武鸣区', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450123', '隆安县', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450124', '马山县', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450125', '上林县', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450126', '宾阳县', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450181', '横州市', '4501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450202', '城中区', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450203', '鱼峰区', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450204', '柳南区', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450205', '柳北区', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450206', '柳江区', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450222', '柳城县', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450223', '鹿寨县', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450224', '融安县', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450225', '融水苗族自治县', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450226', '三江侗族自治县', '4502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450302', '秀峰区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450303', '叠彩区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450304', '象山区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450305', '七星区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450311', '雁山区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450312', '临桂区', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450321', '阳朔县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450323', '灵川县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450324', '全州县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450325', '兴安县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450326', '永福县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450327', '灌阳县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450328', '龙胜各族自治县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450329', '资源县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450330', '平乐县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450332', '恭城瑶族自治县', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450381', '荔浦市', '4503');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450403', '万秀区', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450405', '长洲区', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450406', '龙圩区', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450421', '苍梧县', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450422', '藤县', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450423', '蒙山县', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450481', '岑溪市', '4504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450502', '海城区', '4505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450503', '银海区', '4505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450512', '铁山港区', '4505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450521', '合浦县', '4505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450602', '港口区', '4506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450603', '防城区', '4506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450621', '上思县', '4506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450681', '东兴市', '4506');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450702', '钦南区', '4507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450703', '钦北区', '4507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450721', '灵山县', '4507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450722', '浦北县', '4507');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450802', '港北区', '4508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450803', '港南区', '4508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450804', '覃塘区', '4508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450821', '平南县', '4508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450881', '桂平市', '4508');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450902', '玉州区', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450903', '福绵区', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450921', '容县', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450922', '陆川县', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450923', '博白县', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450924', '兴业县', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('450981', '北流市', '4509');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451002', '右江区', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451003', '田阳区', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451022', '田东县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451024', '德保县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451026', '那坡县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451027', '凌云县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451028', '乐业县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451029', '田林县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451030', '西林县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451031', '隆林各族自治县', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451081', '靖西市', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451082', '平果市', '4510');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451102', '八步区', '4511');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451103', '平桂区', '4511');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451121', '昭平县', '4511');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451122', '钟山县', '4511');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451123', '富川瑶族自治县', '4511');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451202', '金城江区', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451203', '宜州区', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451221', '南丹县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451222', '天峨县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451223', '凤山县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451224', '东兰县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451225', '罗城仫佬族自治县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451226', '环江毛南族自治县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451227', '巴马瑶族自治县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451228', '都安瑶族自治县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451229', '大化瑶族自治县', '4512');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451302', '兴宾区', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451321', '忻城县', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451322', '象州县', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451323', '武宣县', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451324', '金秀瑶族自治县', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451381', '合山市', '4513');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451402', '江州区', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451421', '扶绥县', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451422', '宁明县', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451423', '龙州县', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451424', '大新县', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451425', '天等县', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('451481', '凭祥市', '4514');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460105', '秀英区', '4601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460106', '龙华区', '4601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460107', '琼山区', '4601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460108', '美兰区', '4601');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460202', '海棠区', '4602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460203', '吉阳区', '4602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460204', '天涯区', '4602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460205', '崖州区', '4602');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460321', '西沙群岛', '4603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460322', '南沙群岛', '4603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460323', '中沙群岛的岛礁及其海域', '4603');
INSERT INTO public.base_area (code, name, city_code) VALUES ('460400', '儋州市', '4604');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469001', '五指山市', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469002', '琼海市', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469005', '文昌市', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469006', '万宁市', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469007', '东方市', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469021', '定安县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469022', '屯昌县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469023', '澄迈县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469024', '临高县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469025', '白沙黎族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469026', '昌江黎族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469027', '乐东黎族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469028', '陵水黎族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469029', '保亭黎族苗族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('469030', '琼中黎族苗族自治县', '4690');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500101', '万州区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500102', '涪陵区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500103', '渝中区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500104', '大渡口区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500105', '江北区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500106', '沙坪坝区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500107', '九龙坡区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500108', '南岸区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500109', '北碚区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500110', '綦江区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500111', '大足区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500112', '渝北区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500113', '巴南区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500114', '黔江区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500115', '长寿区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500116', '江津区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500117', '合川区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500118', '永川区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500119', '南川区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500120', '璧山区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500151', '铜梁区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500152', '潼南区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500153', '荣昌区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500154', '开州区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500155', '梁平区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500156', '武隆区', '5001');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500229', '城口县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500230', '丰都县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500231', '垫江县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500233', '忠县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500235', '云阳县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500236', '奉节县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500237', '巫山县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500238', '巫溪县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500240', '石柱土家族自治县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500241', '秀山土家族苗族自治县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500242', '酉阳土家族苗族自治县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('500243', '彭水苗族土家族自治县', '5002');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510104', '锦江区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510105', '青羊区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510106', '金牛区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510107', '武侯区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510108', '成华区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510112', '龙泉驿区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510113', '青白江区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510114', '新都区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510115', '温江区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510116', '双流区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510117', '郫都区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510118', '新津区', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510121', '金堂县', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510129', '大邑县', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510131', '蒲江县', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510181', '都江堰市', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510182', '彭州市', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510183', '邛崃市', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510184', '崇州市', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510185', '简阳市', '5101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510302', '自流井区', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510303', '贡井区', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510304', '大安区', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510311', '沿滩区', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510321', '荣县', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510322', '富顺县', '5103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510402', '东区', '5104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510403', '西区', '5104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510411', '仁和区', '5104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510421', '米易县', '5104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510422', '盐边县', '5104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510502', '江阳区', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510503', '纳溪区', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510504', '龙马潭区', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510521', '泸县', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510522', '合江县', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510524', '叙永县', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510525', '古蔺县', '5105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510603', '旌阳区', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510604', '罗江区', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510623', '中江县', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510681', '广汉市', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510682', '什邡市', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510683', '绵竹市', '5106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510703', '涪城区', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510704', '游仙区', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510705', '安州区', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510722', '三台县', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510723', '盐亭县', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510725', '梓潼县', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510726', '北川羌族自治县', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510727', '平武县', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510781', '江油市', '5107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510802', '利州区', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510811', '昭化区', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510812', '朝天区', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510821', '旺苍县', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510822', '青川县', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510823', '剑阁县', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510824', '苍溪县', '5108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510903', '船山区', '5109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510904', '安居区', '5109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510921', '蓬溪县', '5109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510923', '大英县', '5109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('510981', '射洪市', '5109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511002', '市中区', '5110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511011', '东兴区', '5110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511024', '威远县', '5110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511025', '资中县', '5110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511083', '隆昌市', '5110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511102', '市中区', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511111', '沙湾区', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511112', '五通桥区', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511113', '金口河区', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511123', '犍为县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511124', '井研县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511126', '夹江县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511129', '沐川县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511132', '峨边彝族自治县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511133', '马边彝族自治县', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511181', '峨眉山市', '5111');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511302', '顺庆区', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511303', '高坪区', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511304', '嘉陵区', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511321', '南部县', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511322', '营山县', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511323', '蓬安县', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511324', '仪陇县', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511325', '西充县', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511381', '阆中市', '5113');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511402', '东坡区', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511403', '彭山区', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511421', '仁寿县', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511423', '洪雅县', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511424', '丹棱县', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511425', '青神县', '5114');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511502', '翠屏区', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511503', '南溪区', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511504', '叙州区', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511523', '江安县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511524', '长宁县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511525', '高县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511526', '珙县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511527', '筠连县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511528', '兴文县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511529', '屏山县', '5115');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511602', '广安区', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511603', '前锋区', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511621', '岳池县', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511622', '武胜县', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511623', '邻水县', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511681', '华蓥市', '5116');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511702', '通川区', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511703', '达川区', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511722', '宣汉县', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511723', '开江县', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511724', '大竹县', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511725', '渠县', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511781', '万源市', '5117');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511802', '雨城区', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511803', '名山区', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511822', '荥经县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511823', '汉源县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511824', '石棉县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511825', '天全县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511826', '芦山县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511827', '宝兴县', '5118');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511902', '巴州区', '5119');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511903', '恩阳区', '5119');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511921', '通江县', '5119');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511922', '南江县', '5119');
INSERT INTO public.base_area (code, name, city_code) VALUES ('511923', '平昌县', '5119');
INSERT INTO public.base_area (code, name, city_code) VALUES ('512002', '雁江区', '5120');
INSERT INTO public.base_area (code, name, city_code) VALUES ('512021', '安岳县', '5120');
INSERT INTO public.base_area (code, name, city_code) VALUES ('512022', '乐至县', '5120');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513201', '马尔康市', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513221', '汶川县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513222', '理县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513223', '茂县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513224', '松潘县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513225', '九寨沟县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513226', '金川县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513227', '小金县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513228', '黑水县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513230', '壤塘县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513231', '阿坝县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513232', '若尔盖县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513233', '红原县', '5132');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513301', '康定市', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513322', '泸定县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513323', '丹巴县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513324', '九龙县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513325', '雅江县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513326', '道孚县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513327', '炉霍县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513328', '甘孜县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513329', '新龙县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513330', '德格县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513331', '白玉县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513332', '石渠县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513333', '色达县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513334', '理塘县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513335', '巴塘县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513336', '乡城县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513337', '稻城县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513338', '得荣县', '5133');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513401', '西昌市', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513402', '会理市', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513422', '木里藏族自治县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513423', '盐源县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513424', '德昌县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513426', '会东县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513427', '宁南县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513428', '普格县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513429', '布拖县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513430', '金阳县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513431', '昭觉县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513432', '喜德县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513433', '冕宁县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513434', '越西县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513435', '甘洛县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513436', '美姑县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('513437', '雷波县', '5134');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520102', '南明区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520103', '云岩区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520111', '花溪区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520112', '乌当区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520113', '白云区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520115', '观山湖区', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520121', '开阳县', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520122', '息烽县', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520123', '修文县', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520181', '清镇市', '5201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520201', '钟山区', '5202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520203', '六枝特区', '5202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520204', '水城区', '5202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520281', '盘州市', '5202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520302', '红花岗区', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520303', '汇川区', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520304', '播州区', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520322', '桐梓县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520323', '绥阳县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520324', '正安县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520325', '道真仡佬族苗族自治县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520326', '务川仡佬族苗族自治县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520327', '凤冈县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520328', '湄潭县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520329', '余庆县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520330', '习水县', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520381', '赤水市', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520382', '仁怀市', '5203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520402', '西秀区', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520403', '平坝区', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520422', '普定县', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520423', '镇宁布依族苗族自治县', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520424', '关岭布依族苗族自治县', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520425', '紫云苗族布依族自治县', '5204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520502', '七星关区', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520521', '大方县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520523', '金沙县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520524', '织金县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520525', '纳雍县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520526', '威宁彝族回族苗族自治县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520527', '赫章县', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520581', '黔西市', '5205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520602', '碧江区', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520603', '万山区', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520621', '江口县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520622', '玉屏侗族自治县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520623', '石阡县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520624', '思南县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520625', '印江土家族苗族自治县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520626', '德江县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520627', '沿河土家族自治县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('520628', '松桃苗族自治县', '5206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522301', '兴义市', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522302', '兴仁市', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522323', '普安县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522324', '晴隆县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522325', '贞丰县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522326', '望谟县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522327', '册亨县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522328', '安龙县', '5223');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522601', '凯里市', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522622', '黄平县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522623', '施秉县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522624', '三穗县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522625', '镇远县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522626', '岑巩县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522627', '天柱县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522628', '锦屏县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522629', '剑河县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522630', '台江县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522631', '黎平县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522632', '榕江县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522633', '从江县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522634', '雷山县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522635', '麻江县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522636', '丹寨县', '5226');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522701', '都匀市', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522702', '福泉市', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522722', '荔波县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522723', '贵定县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522725', '瓮安县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522726', '独山县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522727', '平塘县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522728', '罗甸县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522729', '长顺县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522730', '龙里县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522731', '惠水县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('522732', '三都水族自治县', '5227');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530102', '五华区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530103', '盘龙区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530111', '官渡区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530112', '西山区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530113', '东川区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530114', '呈贡区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530115', '晋宁区', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530124', '富民县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530125', '宜良县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530126', '石林彝族自治县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530127', '嵩明县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530128', '禄劝彝族苗族自治县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530129', '寻甸回族彝族自治县', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530181', '安宁市', '5301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530302', '麒麟区', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530303', '沾益区', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530304', '马龙区', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530322', '陆良县', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530323', '师宗县', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530324', '罗平县', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530325', '富源县', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530326', '会泽县', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530381', '宣威市', '5303');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530402', '红塔区', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530403', '江川区', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530423', '通海县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530424', '华宁县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530425', '易门县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530426', '峨山彝族自治县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530427', '新平彝族傣族自治县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530428', '元江哈尼族彝族傣族自治县', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530481', '澄江市', '5304');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530502', '隆阳区', '5305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530521', '施甸县', '5305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530523', '龙陵县', '5305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530524', '昌宁县', '5305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530581', '腾冲市', '5305');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530602', '昭阳区', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530621', '鲁甸县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530622', '巧家县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530623', '盐津县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530624', '大关县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530625', '永善县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530626', '绥江县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530627', '镇雄县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530628', '彝良县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530629', '威信县', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530681', '水富市', '5306');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530702', '古城区', '5307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530721', '玉龙纳西族自治县', '5307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530722', '永胜县', '5307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530723', '华坪县', '5307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530724', '宁蒗彝族自治县', '5307');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530802', '思茅区', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530821', '宁洱哈尼族彝族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530822', '墨江哈尼族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530823', '景东彝族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530824', '景谷傣族彝族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530825', '镇沅彝族哈尼族拉祜族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530826', '江城哈尼族彝族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530827', '孟连傣族拉祜族佤族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530828', '澜沧拉祜族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530829', '西盟佤族自治县', '5308');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530902', '临翔区', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530921', '凤庆县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530922', '云县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530923', '永德县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530924', '镇康县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530925', '双江拉祜族佤族布朗族傣族自治县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530926', '耿马傣族佤族自治县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('530927', '沧源佤族自治县', '5309');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532301', '楚雄市', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532302', '禄丰市', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532322', '双柏县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532323', '牟定县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532324', '南华县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532325', '姚安县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532326', '大姚县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532327', '永仁县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532328', '元谋县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532329', '武定县', '5323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532501', '个旧市', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532502', '开远市', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532503', '蒙自市', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532504', '弥勒市', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532523', '屏边苗族自治县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532524', '建水县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532525', '石屏县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532527', '泸西县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532528', '元阳县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532529', '红河县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532530', '金平苗族瑶族傣族自治县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532531', '绿春县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532532', '河口瑶族自治县', '5325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532601', '文山市', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532622', '砚山县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532623', '西畴县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532624', '麻栗坡县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532625', '马关县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532626', '丘北县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532627', '广南县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532628', '富宁县', '5326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532801', '景洪市', '5328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532822', '勐海县', '5328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532823', '勐腊县', '5328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532901', '大理市', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532922', '漾濞彝族自治县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532923', '祥云县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532924', '宾川县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532925', '弥渡县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532926', '南涧彝族自治县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532927', '巍山彝族回族自治县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532928', '永平县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532929', '云龙县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532930', '洱源县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532931', '剑川县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('532932', '鹤庆县', '5329');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533102', '瑞丽市', '5331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533103', '芒市', '5331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533122', '梁河县', '5331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533123', '盈江县', '5331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533124', '陇川县', '5331');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533301', '泸水市', '5333');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533323', '福贡县', '5333');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533324', '贡山独龙族怒族自治县', '5333');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533325', '兰坪白族普米族自治县', '5333');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533401', '香格里拉市', '5334');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533422', '德钦县', '5334');
INSERT INTO public.base_area (code, name, city_code) VALUES ('533423', '维西傈僳族自治县', '5334');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540102', '城关区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540103', '堆龙德庆区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540104', '达孜区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540121', '林周县', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540122', '当雄县', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540123', '尼木县', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540124', '曲水县', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540127', '墨竹工卡县', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540171', '格尔木藏青工业园区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540172', '拉萨经济技术开发区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540173', '西藏文化旅游创意园区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540174', '达孜工业园区', '5401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540202', '桑珠孜区', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540221', '南木林县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540222', '江孜县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540223', '定日县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540224', '萨迦县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540225', '拉孜县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540226', '昂仁县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540227', '谢通门县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540228', '白朗县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540229', '仁布县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540230', '康马县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540231', '定结县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540232', '仲巴县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540233', '亚东县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540234', '吉隆县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540235', '聂拉木县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540236', '萨嘎县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540237', '岗巴县', '5402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540302', '卡若区', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540321', '江达县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540322', '贡觉县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540323', '类乌齐县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540324', '丁青县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540325', '察雅县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540326', '八宿县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540327', '左贡县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540328', '芒康县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540329', '洛隆县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540330', '边坝县', '5403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540402', '巴宜区', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540421', '工布江达县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540422', '米林县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540423', '墨脱县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540424', '波密县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540425', '察隅县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540426', '朗县', '5404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540502', '乃东区', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540521', '扎囊县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540522', '贡嘎县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540523', '桑日县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540524', '琼结县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540525', '曲松县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540526', '措美县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540527', '洛扎县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540528', '加查县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540529', '隆子县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540530', '错那县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540531', '浪卡子县', '5405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540602', '色尼区', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540621', '嘉黎县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540622', '比如县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540623', '聂荣县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540624', '安多县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540625', '申扎县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540626', '索县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540627', '班戈县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540628', '巴青县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540629', '尼玛县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('540630', '双湖县', '5406');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542521', '普兰县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542522', '札达县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542523', '噶尔县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542524', '日土县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542525', '革吉县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542526', '改则县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('542527', '措勤县', '5425');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610102', '新城区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610103', '碑林区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610104', '莲湖区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610111', '灞桥区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610112', '未央区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610113', '雁塔区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610114', '阎良区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610115', '临潼区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610116', '长安区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610117', '高陵区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610118', '鄠邑区', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610122', '蓝田县', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610124', '周至县', '6101');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610202', '王益区', '6102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610203', '印台区', '6102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610204', '耀州区', '6102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610222', '宜君县', '6102');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610302', '渭滨区', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610303', '金台区', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610304', '陈仓区', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610305', '凤翔区', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610323', '岐山县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610324', '扶风县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610326', '眉县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610327', '陇县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610328', '千阳县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610329', '麟游县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610330', '凤县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610331', '太白县', '6103');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610402', '秦都区', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610403', '杨陵区', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610404', '渭城区', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610422', '三原县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610423', '泾阳县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610424', '乾县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610425', '礼泉县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610426', '永寿县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610428', '长武县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610429', '旬邑县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610430', '淳化县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610431', '武功县', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610481', '兴平市', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610482', '彬州市', '6104');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610502', '临渭区', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610503', '华州区', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610522', '潼关县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610523', '大荔县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610524', '合阳县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610525', '澄城县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610526', '蒲城县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610527', '白水县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610528', '富平县', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610581', '韩城市', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610582', '华阴市', '6105');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610602', '宝塔区', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610603', '安塞区', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610621', '延长县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610622', '延川县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610625', '志丹县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610626', '吴起县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610627', '甘泉县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610628', '富县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610629', '洛川县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610630', '宜川县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610631', '黄龙县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610632', '黄陵县', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610681', '子长市', '6106');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610702', '汉台区', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610703', '南郑区', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610722', '城固县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610723', '洋县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610724', '西乡县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610725', '勉县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610726', '宁强县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610727', '略阳县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610728', '镇巴县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610729', '留坝县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610730', '佛坪县', '6107');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610802', '榆阳区', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610803', '横山区', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610822', '府谷县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610824', '靖边县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610825', '定边县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610826', '绥德县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610827', '米脂县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610828', '佳县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610829', '吴堡县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610830', '清涧县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610831', '子洲县', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610881', '神木市', '6108');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610902', '汉滨区', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610921', '汉阴县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610922', '石泉县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610923', '宁陕县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610924', '紫阳县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610925', '岚皋县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610926', '平利县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610927', '镇坪县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610929', '白河县', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('610981', '旬阳市', '6109');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611002', '商州区', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611021', '洛南县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611022', '丹凤县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611023', '商南县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611024', '山阳县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611025', '镇安县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('611026', '柞水县', '6110');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620102', '城关区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620103', '七里河区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620104', '西固区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620105', '安宁区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620111', '红古区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620121', '永登县', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620122', '皋兰县', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620123', '榆中县', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620171', '兰州新区', '6201');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620201', '嘉峪关市', '6202');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620302', '金川区', '6203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620321', '永昌县', '6203');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620402', '白银区', '6204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620403', '平川区', '6204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620421', '靖远县', '6204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620422', '会宁县', '6204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620423', '景泰县', '6204');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620502', '秦州区', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620503', '麦积区', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620521', '清水县', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620522', '秦安县', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620523', '甘谷县', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620524', '武山县', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620525', '张家川回族自治县', '6205');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620602', '凉州区', '6206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620621', '民勤县', '6206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620622', '古浪县', '6206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620623', '天祝藏族自治县', '6206');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620702', '甘州区', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620721', '肃南裕固族自治县', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620722', '民乐县', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620723', '临泽县', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620724', '高台县', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620725', '山丹县', '6207');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620802', '崆峒区', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620821', '泾川县', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620822', '灵台县', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620823', '崇信县', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620825', '庄浪县', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620826', '静宁县', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620881', '华亭市', '6208');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620902', '肃州区', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620921', '金塔县', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620922', '瓜州县', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620923', '肃北蒙古族自治县', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620924', '阿克塞哈萨克族自治县', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620981', '玉门市', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('620982', '敦煌市', '6209');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621002', '西峰区', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621021', '庆城县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621022', '环县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621023', '华池县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621024', '合水县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621025', '正宁县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621026', '宁县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621027', '镇原县', '6210');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621102', '安定区', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621121', '通渭县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621122', '陇西县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621123', '渭源县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621124', '临洮县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621125', '漳县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621126', '岷县', '6211');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621202', '武都区', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621221', '成县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621222', '文县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621223', '宕昌县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621224', '康县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621225', '西和县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621226', '礼县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621227', '徽县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('621228', '两当县', '6212');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622901', '临夏市', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622921', '临夏县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622922', '康乐县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622923', '永靖县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622924', '广河县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622925', '和政县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622926', '东乡族自治县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('622927', '积石山保安族东乡族撒拉族自治县', '6229');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623001', '合作市', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623021', '临潭县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623022', '卓尼县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623023', '舟曲县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623024', '迭部县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623025', '玛曲县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623026', '碌曲县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('623027', '夏河县', '6230');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630102', '城东区', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630103', '城中区', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630104', '城西区', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630105', '城北区', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630106', '湟中区', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630121', '大通回族土族自治县', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630123', '湟源县', '6301');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630202', '乐都区', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630203', '平安区', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630222', '民和回族土族自治县', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630223', '互助土族自治县', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630224', '化隆回族自治县', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('630225', '循化撒拉族自治县', '6302');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632221', '门源回族自治县', '6322');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632222', '祁连县', '6322');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632223', '海晏县', '6322');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632224', '刚察县', '6322');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632301', '同仁市', '6323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632322', '尖扎县', '6323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632323', '泽库县', '6323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632324', '河南蒙古族自治县', '6323');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632521', '共和县', '6325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632522', '同德县', '6325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632523', '贵德县', '6325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632524', '兴海县', '6325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632525', '贵南县', '6325');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632621', '玛沁县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632622', '班玛县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632623', '甘德县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632624', '达日县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632625', '久治县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632626', '玛多县', '6326');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632701', '玉树市', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632722', '杂多县', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632723', '称多县', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632724', '治多县', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632725', '囊谦县', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632726', '曲麻莱县', '6327');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632801', '格尔木市', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632802', '德令哈市', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632803', '茫崖市', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632821', '乌兰县', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632822', '都兰县', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632823', '天峻县', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('632857', '大柴旦行政委员会', '6328');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640104', '兴庆区', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640105', '西夏区', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640106', '金凤区', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640121', '永宁县', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640122', '贺兰县', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640181', '灵武市', '6401');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640202', '大武口区', '6402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640205', '惠农区', '6402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640221', '平罗县', '6402');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640302', '利通区', '6403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640303', '红寺堡区', '6403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640323', '盐池县', '6403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640324', '同心县', '6403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640381', '青铜峡市', '6403');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640402', '原州区', '6404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640422', '西吉县', '6404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640423', '隆德县', '6404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640424', '泾源县', '6404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640425', '彭阳县', '6404');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640502', '沙坡头区', '6405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640521', '中宁县', '6405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('640522', '海原县', '6405');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650102', '天山区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650103', '沙依巴克区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650104', '新市区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650105', '水磨沟区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650106', '头屯河区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650107', '达坂城区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650109', '米东区', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650121', '乌鲁木齐县', '6501');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650202', '独山子区', '6502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650203', '克拉玛依区', '6502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650204', '白碱滩区', '6502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650205', '乌尔禾区', '6502');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650402', '高昌区', '6504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650421', '鄯善县', '6504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650422', '托克逊县', '6504');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650502', '伊州区', '6505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650521', '巴里坤哈萨克自治县', '6505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('650522', '伊吾县', '6505');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652301', '昌吉市', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652302', '阜康市', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652323', '呼图壁县', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652324', '玛纳斯县', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652325', '奇台县', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652327', '吉木萨尔县', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652328', '木垒哈萨克自治县', '6523');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652701', '博乐市', '6527');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652702', '阿拉山口市', '6527');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652722', '精河县', '6527');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652723', '温泉县', '6527');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652801', '库尔勒市', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652822', '轮台县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652823', '尉犁县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652824', '若羌县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652825', '且末县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652826', '焉耆回族自治县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652827', '和静县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652828', '和硕县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652829', '博湖县', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652871', '库尔勒经济技术开发区', '6528');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652901', '阿克苏市', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652902', '库车市', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652922', '温宿县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652924', '沙雅县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652925', '新和县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652926', '拜城县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652927', '乌什县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652928', '阿瓦提县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('652929', '柯坪县', '6529');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653001', '阿图什市', '6530');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653022', '阿克陶县', '6530');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653023', '阿合奇县', '6530');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653024', '乌恰县', '6530');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653101', '喀什市', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653121', '疏附县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653122', '疏勒县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653123', '英吉沙县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653124', '泽普县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653125', '莎车县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653126', '叶城县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653127', '麦盖提县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653128', '岳普湖县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653129', '伽师县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653130', '巴楚县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653131', '塔什库尔干塔吉克自治县', '6531');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653201', '和田市', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653221', '和田县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653222', '墨玉县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653223', '皮山县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653224', '洛浦县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653225', '策勒县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653226', '于田县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('653227', '民丰县', '6532');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654002', '伊宁市', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654003', '奎屯市', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654004', '霍尔果斯市', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654021', '伊宁县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654022', '察布查尔锡伯自治县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654023', '霍城县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654024', '巩留县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654025', '新源县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654026', '昭苏县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654027', '特克斯县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654028', '尼勒克县', '6540');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654201', '塔城市', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654202', '乌苏市', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654203', '沙湾市', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654221', '额敏县', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654224', '托里县', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654225', '裕民县', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654226', '和布克赛尔蒙古自治县', '6542');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654301', '阿勒泰市', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654321', '布尔津县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654322', '富蕴县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654323', '福海县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654324', '哈巴河县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654325', '青河县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('654326', '吉木乃县', '6543');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659001', '石河子市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659002', '阿拉尔市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659003', '图木舒克市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659004', '五家渠市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659005', '北屯市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659006', '铁门关市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659007', '双河市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659008', '可克达拉市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659009', '昆玉市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659010', '胡杨河市', '6590');
INSERT INTO public.base_area (code, name, city_code) VALUES ('659011', '新星市', '6590');

--
-- Data for Name: base_city; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.base_city (code, name, province_code) VALUES ('1101', '市辖区', '11');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1201', '市辖区', '12');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1301', '石家庄市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1302', '唐山市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1303', '秦皇岛市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1304', '邯郸市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1305', '邢台市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1306', '保定市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1307', '张家口市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1308', '承德市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1309', '沧州市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1310', '廊坊市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1311', '衡水市', '13');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1401', '太原市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1402', '大同市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1403', '阳泉市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1404', '长治市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1405', '晋城市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1406', '朔州市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1407', '晋中市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1408', '运城市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1409', '忻州市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1410', '临汾市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1411', '吕梁市', '14');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1501', '呼和浩特市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1502', '包头市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1503', '乌海市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1504', '赤峰市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1505', '通辽市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1506', '鄂尔多斯市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1507', '呼伦贝尔市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1508', '巴彦淖尔市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1509', '乌兰察布市', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1522', '兴安盟', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1525', '锡林郭勒盟', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('1529', '阿拉善盟', '15');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2101', '沈阳市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2102', '大连市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2103', '鞍山市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2104', '抚顺市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2105', '本溪市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2106', '丹东市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2107', '锦州市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2108', '营口市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2109', '阜新市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2110', '辽阳市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2111', '盘锦市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2112', '铁岭市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2113', '朝阳市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2114', '葫芦岛市', '21');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2201', '长春市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2202', '吉林市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2203', '四平市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2204', '辽源市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2205', '通化市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2206', '白山市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2207', '松原市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2208', '白城市', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2224', '延边朝鲜族自治州', '22');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2301', '哈尔滨市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2302', '齐齐哈尔市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2303', '鸡西市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2304', '鹤岗市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2305', '双鸭山市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2306', '大庆市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2307', '伊春市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2308', '佳木斯市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2309', '七台河市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2310', '牡丹江市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2311', '黑河市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2312', '绥化市', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('2327', '大兴安岭地区', '23');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3101', '市辖区', '31');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3201', '南京市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3202', '无锡市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3203', '徐州市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3204', '常州市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3205', '苏州市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3206', '南通市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3207', '连云港市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3208', '淮安市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3209', '盐城市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3210', '扬州市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3211', '镇江市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3212', '泰州市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3213', '宿迁市', '32');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3301', '杭州市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3302', '宁波市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3303', '温州市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3304', '嘉兴市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3305', '湖州市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3306', '绍兴市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3307', '金华市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3308', '衢州市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3309', '舟山市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3310', '台州市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3311', '丽水市', '33');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3401', '合肥市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3402', '芜湖市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3403', '蚌埠市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3404', '淮南市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3405', '马鞍山市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3406', '淮北市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3407', '铜陵市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3408', '安庆市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3410', '黄山市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3411', '滁州市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3412', '阜阳市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3413', '宿州市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3415', '六安市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3416', '亳州市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3417', '池州市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3418', '宣城市', '34');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3501', '福州市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3502', '厦门市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3503', '莆田市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3504', '三明市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3505', '泉州市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3506', '漳州市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3507', '南平市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3508', '龙岩市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3509', '宁德市', '35');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3601', '南昌市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3602', '景德镇市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3603', '萍乡市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3604', '九江市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3605', '新余市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3606', '鹰潭市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3607', '赣州市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3608', '吉安市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3609', '宜春市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3610', '抚州市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3611', '上饶市', '36');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3701', '济南市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3702', '青岛市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3703', '淄博市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3704', '枣庄市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3705', '东营市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3706', '烟台市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3707', '潍坊市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3708', '济宁市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3709', '泰安市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3710', '威海市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3711', '日照市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3713', '临沂市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3714', '德州市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3715', '聊城市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3716', '滨州市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('3717', '菏泽市', '37');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4101', '郑州市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4102', '开封市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4103', '洛阳市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4104', '平顶山市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4105', '安阳市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4106', '鹤壁市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4107', '新乡市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4108', '焦作市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4109', '濮阳市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4110', '许昌市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4111', '漯河市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4112', '三门峡市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4113', '南阳市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4114', '商丘市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4115', '信阳市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4116', '周口市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4117', '驻马店市', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4190', '省直辖县级行政区划', '41');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4201', '武汉市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4202', '黄石市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4203', '十堰市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4205', '宜昌市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4206', '襄阳市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4207', '鄂州市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4208', '荆门市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4209', '孝感市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4210', '荆州市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4211', '黄冈市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4212', '咸宁市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4213', '随州市', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4228', '恩施土家族苗族自治州', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4290', '省直辖县级行政区划', '42');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4301', '长沙市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4302', '株洲市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4303', '湘潭市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4304', '衡阳市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4305', '邵阳市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4306', '岳阳市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4307', '常德市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4308', '张家界市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4309', '益阳市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4310', '郴州市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4311', '永州市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4312', '怀化市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4313', '娄底市', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4331', '湘西土家族苗族自治州', '43');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4401', '广州市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4402', '韶关市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4403', '深圳市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4404', '珠海市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4405', '汕头市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4406', '佛山市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4407', '江门市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4408', '湛江市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4409', '茂名市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4412', '肇庆市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4413', '惠州市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4414', '梅州市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4415', '汕尾市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4416', '河源市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4417', '阳江市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4418', '清远市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4419', '东莞市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4420', '中山市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4451', '潮州市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4452', '揭阳市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4453', '云浮市', '44');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4501', '南宁市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4502', '柳州市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4503', '桂林市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4504', '梧州市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4505', '北海市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4506', '防城港市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4507', '钦州市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4508', '贵港市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4509', '玉林市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4510', '百色市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4511', '贺州市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4512', '河池市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4513', '来宾市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4514', '崇左市', '45');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4601', '海口市', '46');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4602', '三亚市', '46');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4603', '三沙市', '46');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4604', '儋州市', '46');
INSERT INTO public.base_city (code, name, province_code) VALUES ('4690', '省直辖县级行政区划', '46');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5001', '市辖区', '50');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5002', '县', '50');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5101', '成都市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5103', '自贡市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5104', '攀枝花市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5105', '泸州市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5106', '德阳市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5107', '绵阳市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5108', '广元市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5109', '遂宁市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5110', '内江市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5111', '乐山市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5113', '南充市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5114', '眉山市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5115', '宜宾市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5116', '广安市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5117', '达州市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5118', '雅安市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5119', '巴中市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5120', '资阳市', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5132', '阿坝藏族羌族自治州', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5133', '甘孜藏族自治州', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5134', '凉山彝族自治州', '51');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5201', '贵阳市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5202', '六盘水市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5203', '遵义市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5204', '安顺市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5205', '毕节市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5206', '铜仁市', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5223', '黔西南布依族苗族自治州', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5226', '黔东南苗族侗族自治州', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5227', '黔南布依族苗族自治州', '52');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5301', '昆明市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5303', '曲靖市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5304', '玉溪市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5305', '保山市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5306', '昭通市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5307', '丽江市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5308', '普洱市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5309', '临沧市', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5323', '楚雄彝族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5325', '红河哈尼族彝族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5326', '文山壮族苗族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5328', '西双版纳傣族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5329', '大理白族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5331', '德宏傣族景颇族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5333', '怒江傈僳族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5334', '迪庆藏族自治州', '53');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5401', '拉萨市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5402', '日喀则市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5403', '昌都市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5404', '林芝市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5405', '山南市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5406', '那曲市', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('5425', '阿里地区', '54');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6101', '西安市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6102', '铜川市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6103', '宝鸡市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6104', '咸阳市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6105', '渭南市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6106', '延安市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6107', '汉中市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6108', '榆林市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6109', '安康市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6110', '商洛市', '61');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6201', '兰州市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6202', '嘉峪关市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6203', '金昌市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6204', '白银市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6205', '天水市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6206', '武威市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6207', '张掖市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6208', '平凉市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6209', '酒泉市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6210', '庆阳市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6211', '定西市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6212', '陇南市', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6229', '临夏回族自治州', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6230', '甘南藏族自治州', '62');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6301', '西宁市', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6302', '海东市', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6322', '海北藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6323', '黄南藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6325', '海南藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6326', '果洛藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6327', '玉树藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6328', '海西蒙古族藏族自治州', '63');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6401', '银川市', '64');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6402', '石嘴山市', '64');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6403', '吴忠市', '64');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6404', '固原市', '64');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6405', '中卫市', '64');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6501', '乌鲁木齐市', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6502', '克拉玛依市', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6504', '吐鲁番市', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6505', '哈密市', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6523', '昌吉回族自治州', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6527', '博尔塔拉蒙古自治州', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6528', '巴音郭楞蒙古自治州', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6529', '阿克苏地区', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6530', '克孜勒苏柯尔克孜自治州', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6531', '喀什地区', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6532', '和田地区', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6540', '伊犁哈萨克自治州', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6542', '塔城地区', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6543', '阿勒泰地区', '65');
INSERT INTO public.base_city (code, name, province_code) VALUES ('6590', '自治区直辖县级行政区划', '65');

--
-- Data for Name: base_province; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.base_province (code, name) VALUES ('11', '北京市');
INSERT INTO public.base_province (code, name) VALUES ('12', '天津市');
INSERT INTO public.base_province (code, name) VALUES ('13', '河北省');
INSERT INTO public.base_province (code, name) VALUES ('14', '山西省');
INSERT INTO public.base_province (code, name) VALUES ('15', '内蒙古自治区');
INSERT INTO public.base_province (code, name) VALUES ('21', '辽宁省');
INSERT INTO public.base_province (code, name) VALUES ('22', '吉林省');
INSERT INTO public.base_province (code, name) VALUES ('23', '黑龙江省');
INSERT INTO public.base_province (code, name) VALUES ('31', '上海市');
INSERT INTO public.base_province (code, name) VALUES ('32', '江苏省');
INSERT INTO public.base_province (code, name) VALUES ('33', '浙江省');
INSERT INTO public.base_province (code, name) VALUES ('34', '安徽省');
INSERT INTO public.base_province (code, name) VALUES ('35', '福建省');
INSERT INTO public.base_province (code, name) VALUES ('36', '江西省');
INSERT INTO public.base_province (code, name) VALUES ('37', '山东省');
INSERT INTO public.base_province (code, name) VALUES ('41', '河南省');
INSERT INTO public.base_province (code, name) VALUES ('42', '湖北省');
INSERT INTO public.base_province (code, name) VALUES ('43', '湖南省');
INSERT INTO public.base_province (code, name) VALUES ('44', '广东省');
INSERT INTO public.base_province (code, name) VALUES ('45', '广西壮族自治区');
INSERT INTO public.base_province (code, name) VALUES ('46', '海南省');
INSERT INTO public.base_province (code, name) VALUES ('50', '重庆市');
INSERT INTO public.base_province (code, name) VALUES ('51', '四川省');
INSERT INTO public.base_province (code, name) VALUES ('52', '贵州省');
INSERT INTO public.base_province (code, name) VALUES ('53', '云南省');
INSERT INTO public.base_province (code, name) VALUES ('54', '西藏自治区');
INSERT INTO public.base_province (code, name) VALUES ('61', '陕西省');
INSERT INTO public.base_province (code, name) VALUES ('62', '甘肃省');
INSERT INTO public.base_province (code, name) VALUES ('63', '青海省');
INSERT INTO public.base_province (code, name) VALUES ('64', '宁夏回族自治区');
INSERT INTO public.base_province (code, name) VALUES ('65', '新疆维吾尔自治区');

--
-- Data for Name: base_street; Type: TABLE DATA; Schema: public; Owner: -
--

--
-- Data for Name: base_user_protocol; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000001, '用户协议', 'DaxPay 用户服务协议', 'USER_AGREEMENT', 'WEB', true, 'zh-CN', 1, '2026-10-05 00:00:00+00', 1, '2026-10-05 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000002, '隐私政策', 'DaxPay 隐私政策', 'PRIVACY_POLICY', 'WEB', true, 'zh-CN', 1, '2026-10-05 00:00:00+00', 1, '2026-10-05 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000003, '用户协议', 'DaxPay 用户服务协议', 'USER_AGREEMENT', 'MINIAPP', true, 'zh-CN', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000004, '隐私政策', 'DaxPay 隐私政策', 'PRIVACY_POLICY', 'MINIAPP', true, 'zh-CN', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000011, '用户协议', 'DaxPay 用户服务协议', 'USER_AGREEMENT', 'APP', true, 'zh-CN', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000012, '隐私政策', 'DaxPay 隐私政策', 'PRIVACY_POLICY', 'APP', true, 'zh-CN', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000013, '第三方信息共享清单', 'DaxPay 第三方信息共享清单', 'THIRD_PARTY_INFO', 'WEB', true, 'zh-CN', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol (id, name, show_name, type, client_type, default_protocol, default_language, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000014, '未成年人隐私说明', 'DaxPay 未成年人隐私说明', 'CHILDREN_POLICY', 'WEB', true, 'zh-CN', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);

--
-- Data for Name: base_user_protocol_item; Type: TABLE DATA; Schema: public; Owner: -
--

--
-- Data for Name: base_user_protocol_version; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000101, 2091000000000000001, 'zh-CN', 1, 'v1.0', 'DaxPay 用户服务协议', '## 一、协议的接受

欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。

## 二、服务说明

本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。

## 三、用户账号

1. 您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。
2. 您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。
3. 如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。

## 四、用户行为规范

您承诺不利用本平台从事下列行为：

1. 违反国家法律法规的行为；
2. 侵犯他人合法权益的行为；
3. 虚假交易、洗钱、套现等违规支付行为；
4. 破坏本平台系统安全或干扰正常运行的行为；
5. 其他损害本平台或第三方权益的行为。

## 五、知识产权

本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。

## 六、免责声明

1. 因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。
2. 本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。
3. 对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。

## 七、协议的变更

本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。

## 八、适用法律与争议解决

本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。', '<h2>一、协议的接受</h2>
<p>欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。</p>
<h2>二、服务说明</h2>
<p>本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。</p>
<h2>三、用户账号</h2>
<ol>
<li>您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。</li>
<li>您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。</li>
<li>如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。</li>
</ol>
<h2>四、用户行为规范</h2>
<p>您承诺不利用本平台从事下列行为：</p>
<ol>
<li>违反国家法律法规的行为；</li>
<li>侵犯他人合法权益的行为；</li>
<li>虚假交易、洗钱、套现等违规支付行为；</li>
<li>破坏本平台系统安全或干扰正常运行的行为；</li>
<li>其他损害本平台或第三方权益的行为。</li>
</ol>
<h2>五、知识产权</h2>
<p>本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。</p>
<h2>六、免责声明</h2>
<ol>
<li>因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。</li>
<li>本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。</li>
<li>对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。</li>
</ol>
<h2>七、协议的变更</h2>
<p>本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。</p>
<h2>八、适用法律与争议解决</h2>
<p>本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。</p>', 'MARKDOWN', 'PUBLISHED', '2026-10-05 00:00:00+00', '平台默认用户服务协议模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-10-05 00:00:00+00', 1, '2026-10-05 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000102, 2091000000000000002, 'zh-CN', 1, 'v1.0', 'DaxPay 隐私政策', 'DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。

## 一、信息收集

本平台在您使用服务过程中可能收集以下信息：

1. 账号信息：用户名、密码（加密存储）、角色信息；
2. 交易信息：订单数据、交易记录、资金流水；
3. 设备信息：设备标识、操作系统、网络状态；
4. 日志信息：登录时间、操作日志、访问记录。

## 二、信息使用

收集的信息将用于：

1. 提供支付管理与交易服务；
2. 身份验证与安全保障；
3. 数据统计与业务分析；
4. 风险控制与反欺诈；
5. 法律法规要求或监管需要。

## 三、信息共享

本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：

1. 获得您的明确同意；
2. 根据法律法规或有权机关的要求；
3. 与合作支付通道完成交易（仅限必要信息）；
4. 为维护本平台合法权益。

## 四、信息安全

本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。

## 五、用户权利

您对个人信息享有以下权利：

1. 查询、更正个人信息；
2. 删除个人信息或注销账号；
3. 撤回授权同意；
4. 投诉举报。

行使上述权利请联系本平台客服。

## 六、未成年人保护

本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。

## 七、隐私政策变更

本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。', '<p>DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。</p>
<h2>一、信息收集</h2>
<p>本平台在您使用服务过程中可能收集以下信息：</p>
<ol>
<li>账号信息：用户名、密码（加密存储）、角色信息；</li>
<li>交易信息：订单数据、交易记录、资金流水；</li>
<li>设备信息：设备标识、操作系统、网络状态；</li>
<li>日志信息：登录时间、操作日志、访问记录。</li>
</ol>
<h2>二、信息使用</h2>
<p>收集的信息将用于：</p>
<ol>
<li>提供支付管理与交易服务；</li>
<li>身份验证与安全保障；</li>
<li>数据统计与业务分析；</li>
<li>风险控制与反欺诈；</li>
<li>法律法规要求或监管需要。</li>
</ol>
<h2>三、信息共享</h2>
<p>本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：</p>
<ol>
<li>获得您的明确同意；</li>
<li>根据法律法规或有权机关的要求；</li>
<li>与合作支付通道完成交易（仅限必要信息）；</li>
<li>为维护本平台合法权益。</li>
</ol>
<h2>四、信息安全</h2>
<p>本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。</p>
<h2>五、用户权利</h2>
<p>您对个人信息享有以下权利：</p>
<ol>
<li>查询、更正个人信息；</li>
<li>删除个人信息或注销账号；</li>
<li>撤回授权同意；</li>
<li>投诉举报。</li>
</ol>
<p>行使上述权利请联系本平台客服。</p>
<h2>六、未成年人保护</h2>
<p>本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。</p>
<h2>七、隐私政策变更</h2>
<p>本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。</p>', 'MARKDOWN', 'PUBLISHED', '2026-10-05 00:00:00+00', '平台默认隐私政策模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-10-05 00:00:00+00', 1, '2026-10-05 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000103, 2091000000000000003, 'zh-CN', 1, 'v1.0', 'DaxPay 用户服务协议', '## 一、协议的接受

欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。

## 二、服务说明

本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。

## 三、用户账号

1. 您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。
2. 您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。
3. 如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。

## 四、用户行为规范

您承诺不利用本平台从事下列行为：

1. 违反国家法律法规的行为；
2. 侵犯他人合法权益的行为；
3. 虚假交易、洗钱、套现等违规支付行为；
4. 破坏本平台系统安全或干扰正常运行的行为；
5. 其他损害本平台或第三方权益的行为。

## 五、知识产权

本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。

## 六、免责声明

1. 因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。
2. 本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。
3. 对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。

## 七、协议的变更

本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。

## 八、适用法律与争议解决

本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。', '<h2>一、协议的接受</h2>
<p>欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。</p>
<h2>二、服务说明</h2>
<p>本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。</p>
<h2>三、用户账号</h2>
<ol>
<li>您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。</li>
<li>您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。</li>
<li>如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。</li>
</ol>
<h2>四、用户行为规范</h2>
<p>您承诺不利用本平台从事下列行为：</p>
<ol>
<li>违反国家法律法规的行为；</li>
<li>侵犯他人合法权益的行为；</li>
<li>虚假交易、洗钱、套现等违规支付行为；</li>
<li>破坏本平台系统安全或干扰正常运行的行为；</li>
<li>其他损害本平台或第三方权益的行为。</li>
</ol>
<h2>五、知识产权</h2>
<p>本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。</p>
<h2>六、免责声明</h2>
<ol>
<li>因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。</li>
<li>本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。</li>
<li>对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。</li>
</ol>
<h2>七、协议的变更</h2>
<p>本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。</p>
<h2>八、适用法律与争议解决</h2>
<p>本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', '小程序端用户服务协议模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000104, 2091000000000000003, 'en-US', 1, 'v1.0', 'DaxPay Terms of Service', '## 1. Acceptance of Terms

Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.

## 2. Service Description

The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.

## 3. User Account

1. You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.
2. You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.
3. If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.

## 4. User Conduct

You agree not to use the Platform to engage in the following:

1. Acts that violate applicable laws and regulations;
2. Acts that infringe upon the lawful rights of others;
3. Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;
4. Acts that compromise the Platform''s system security or interfere with its normal operation;
5. Other acts that harm the rights of the Platform or any third party.

## 5. Intellectual Property

All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.

## 6. Disclaimer

1. The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.
2. The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.
3. The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.

## 7. Changes to the Agreement

The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.

## 8. Governing Law and Dispute Resolution

The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.', '<h2>1. Acceptance of Terms</h2>
<p>Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.</p>
<h2>2. Service Description</h2>
<p>The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.</p>
<h2>3. User Account</h2>
<ol>
<li>You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.</li>
<li>You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.</li>
<li>If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.</li>
</ol>
<h2>4. User Conduct</h2>
<p>You agree not to use the Platform to engage in the following:</p>
<ol>
<li>Acts that violate applicable laws and regulations;</li>
<li>Acts that infringe upon the lawful rights of others;</li>
<li>Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;</li>
<li>Acts that compromise the Platform''s system security or interfere with its normal operation;</li>
<li>Other acts that harm the rights of the Platform or any third party.</li>
</ol>
<h2>5. Intellectual Property</h2>
<p>All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.</p>
<h2>6. Disclaimer</h2>
<ol>
<li>The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.</li>
<li>The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.</li>
<li>The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.</li>
</ol>
<h2>7. Changes to the Agreement</h2>
<p>The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.</p>
<h2>8. Governing Law and Dispute Resolution</h2>
<p>The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', 'English template of the mini program terms of service', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000105, 2091000000000000004, 'zh-CN', 1, 'v1.0', 'DaxPay 隐私政策', 'DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。

## 一、信息收集

本平台在您使用服务过程中可能收集以下信息：

1. 账号信息：用户名、密码（加密存储）、角色信息；
2. 交易信息：订单数据、交易记录、资金流水；
3. 设备信息：设备标识、操作系统、网络状态；
4. 日志信息：登录时间、操作日志、访问记录。

## 二、信息使用

收集的信息将用于：

1. 提供支付管理与交易服务；
2. 身份验证与安全保障；
3. 数据统计与业务分析；
4. 风险控制与反欺诈；
5. 法律法规要求或监管需要。

## 三、信息共享

本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：

1. 获得您的明确同意；
2. 根据法律法规或有权机关的要求；
3. 与合作支付通道完成交易（仅限必要信息）；
4. 为维护本平台合法权益。

## 四、信息安全

本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。

## 五、用户权利

您对个人信息享有以下权利：

1. 查询、更正个人信息；
2. 删除个人信息或注销账号；
3. 撤回授权同意；
4. 投诉举报。

行使上述权利请联系本平台客服。

## 六、未成年人保护

本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。

## 七、隐私政策变更

本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。', '<p>DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。</p>
<h2>一、信息收集</h2>
<p>本平台在您使用服务过程中可能收集以下信息：</p>
<ol>
<li>账号信息：用户名、密码（加密存储）、角色信息；</li>
<li>交易信息：订单数据、交易记录、资金流水；</li>
<li>设备信息：设备标识、操作系统、网络状态；</li>
<li>日志信息：登录时间、操作日志、访问记录。</li>
</ol>
<h2>二、信息使用</h2>
<p>收集的信息将用于：</p>
<ol>
<li>提供支付管理与交易服务；</li>
<li>身份验证与安全保障；</li>
<li>数据统计与业务分析；</li>
<li>风险控制与反欺诈；</li>
<li>法律法规要求或监管需要。</li>
</ol>
<h2>三、信息共享</h2>
<p>本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：</p>
<ol>
<li>获得您的明确同意；</li>
<li>根据法律法规或有权机关的要求；</li>
<li>与合作支付通道完成交易（仅限必要信息）；</li>
<li>为维护本平台合法权益。</li>
</ol>
<h2>四、信息安全</h2>
<p>本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。</p>
<h2>五、用户权利</h2>
<p>您对个人信息享有以下权利：</p>
<ol>
<li>查询、更正个人信息；</li>
<li>删除个人信息或注销账号；</li>
<li>撤回授权同意；</li>
<li>投诉举报。</li>
</ol>
<p>行使上述权利请联系本平台客服。</p>
<h2>六、未成年人保护</h2>
<p>本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。</p>
<h2>七、隐私政策变更</h2>
<p>本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', '小程序端隐私政策模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000106, 2091000000000000004, 'en-US', 1, 'v1.0', 'DaxPay Privacy Policy', 'DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.

## 1. Information Collection

The Platform may collect the following information when you use our services:

1. Account information: username, password (encrypted), role information;
2. Transaction information: order data, transaction records, fund flow;
3. Device information: device identifier, operating system, network status;
4. Log information: login time, operation logs, access records.

## 2. Information Use

The collected information will be used for:

1. Providing payment management and transaction services;
2. Identity verification and security;
3. Data statistics and business analysis;
4. Risk control and anti-fraud;
5. Legal or regulatory requirements.

## 3. Information Sharing

The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:

1. With your explicit consent;
2. As required by laws, regulations, or competent authorities;
3. With partner payment channels to complete transactions (only necessary information);
4. To protect the Platform''s lawful rights.

## 4. Information Security

The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.

## 5. User Rights

You have the following rights regarding your personal information:

1. Access and correct your personal information;
2. Delete your personal information or deactivate your account;
3. Withdraw your consent;
4. File complaints or reports.

To exercise these rights, please contact the Platform''s customer service.

## 6. Protection of Minors

The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.

## 7. Changes to this Privacy Policy

The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.', '<p>DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.</p>
<h2>1. Information Collection</h2>
<p>The Platform may collect the following information when you use our services:</p>
<ol>
<li>Account information: username, password (encrypted), role information;</li>
<li>Transaction information: order data, transaction records, fund flow;</li>
<li>Device information: device identifier, operating system, network status;</li>
<li>Log information: login time, operation logs, access records.</li>
</ol>
<h2>2. Information Use</h2>
<p>The collected information will be used for:</p>
<ol>
<li>Providing payment management and transaction services;</li>
<li>Identity verification and security;</li>
<li>Data statistics and business analysis;</li>
<li>Risk control and anti-fraud;</li>
<li>Legal or regulatory requirements.</li>
</ol>
<h2>3. Information Sharing</h2>
<p>The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:</p>
<ol>
<li>With your explicit consent;</li>
<li>As required by laws, regulations, or competent authorities;</li>
<li>With partner payment channels to complete transactions (only necessary information);</li>
<li>To protect the Platform''s lawful rights.</li>
</ol>
<h2>4. Information Security</h2>
<p>The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.</p>
<h2>5. User Rights</h2>
<p>You have the following rights regarding your personal information:</p>
<ol>
<li>Access and correct your personal information;</li>
<li>Delete your personal information or deactivate your account;</li>
<li>Withdraw your consent;</li>
<li>File complaints or reports.</li>
</ol>
<p>To exercise these rights, please contact the Platform''s customer service.</p>
<h2>6. Protection of Minors</h2>
<p>The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.</p>
<h2>7. Changes to this Privacy Policy</h2>
<p>The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', 'English template of the mini program privacy policy', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000107, 2091000000000000001, 'en-US', 1, 'v1.0', 'DaxPay Terms of Service', '## 1. Acceptance of Terms

Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.

## 2. Service Description

The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.

## 3. User Account

1. You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.
2. You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.
3. If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.

## 4. User Conduct

You agree not to use the Platform to engage in the following:

1. Acts that violate applicable laws and regulations;
2. Acts that infringe upon the lawful rights of others;
3. Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;
4. Acts that compromise the Platform''s system security or interfere with its normal operation;
5. Other acts that harm the rights of the Platform or any third party.

## 5. Intellectual Property

All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.

## 6. Disclaimer

1. The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.
2. The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.
3. The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.

## 7. Changes to the Agreement

The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.

## 8. Governing Law and Dispute Resolution

The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.', '<h2>1. Acceptance of Terms</h2>
<p>Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.</p>
<h2>2. Service Description</h2>
<p>The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.</p>
<h2>3. User Account</h2>
<ol>
<li>You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.</li>
<li>You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.</li>
<li>If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.</li>
</ol>
<h2>4. User Conduct</h2>
<p>You agree not to use the Platform to engage in the following:</p>
<ol>
<li>Acts that violate applicable laws and regulations;</li>
<li>Acts that infringe upon the lawful rights of others;</li>
<li>Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;</li>
<li>Acts that compromise the Platform''s system security or interfere with its normal operation;</li>
<li>Other acts that harm the rights of the Platform or any third party.</li>
</ol>
<h2>5. Intellectual Property</h2>
<p>All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.</p>
<h2>6. Disclaimer</h2>
<ol>
<li>The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.</li>
<li>The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.</li>
<li>The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.</li>
</ol>
<h2>7. Changes to the Agreement</h2>
<p>The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.</p>
<h2>8. Governing Law and Dispute Resolution</h2>
<p>The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', 'Web 端用户服务协议英文模板', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000108, 2091000000000000002, 'en-US', 1, 'v1.0', 'DaxPay Privacy Policy', 'DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.

## 1. Information Collection

The Platform may collect the following information when you use our services:

1. Account information: username, password (encrypted), role information;
2. Transaction information: order data, transaction records, fund flow;
3. Device information: device identifier, operating system, network status;
4. Log information: login time, operation logs, access records.

## 2. Information Use

The collected information will be used for:

1. Providing payment management and transaction services;
2. Identity verification and security;
3. Data statistics and business analysis;
4. Risk control and anti-fraud;
5. Legal or regulatory requirements.

## 3. Information Sharing

The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:

1. With your explicit consent;
2. As required by laws, regulations, or competent authorities;
3. With partner payment channels to complete transactions (only necessary information);
4. To protect the Platform''s lawful rights.

## 4. Information Security

The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.

## 5. User Rights

You have the following rights regarding your personal information:

1. Access and correct your personal information;
2. Delete your personal information or deactivate your account;
3. Withdraw your consent;
4. File complaints or reports.

To exercise these rights, please contact the Platform''s customer service.

## 6. Protection of Minors

The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.

## 7. Changes to this Privacy Policy

The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.', '<p>DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.</p>
<h2>1. Information Collection</h2>
<p>The Platform may collect the following information when you use our services:</p>
<ol>
<li>Account information: username, password (encrypted), role information;</li>
<li>Transaction information: order data, transaction records, fund flow;</li>
<li>Device information: device identifier, operating system, network status;</li>
<li>Log information: login time, operation logs, access records.</li>
</ol>
<h2>2. Information Use</h2>
<p>The collected information will be used for:</p>
<ol>
<li>Providing payment management and transaction services;</li>
<li>Identity verification and security;</li>
<li>Data statistics and business analysis;</li>
<li>Risk control and anti-fraud;</li>
<li>Legal or regulatory requirements.</li>
</ol>
<h2>3. Information Sharing</h2>
<p>The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:</p>
<ol>
<li>With your explicit consent;</li>
<li>As required by laws, regulations, or competent authorities;</li>
<li>With partner payment channels to complete transactions (only necessary information);</li>
<li>To protect the Platform''s lawful rights.</li>
</ol>
<h2>4. Information Security</h2>
<p>The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.</p>
<h2>5. User Rights</h2>
<p>You have the following rights regarding your personal information:</p>
<ol>
<li>Access and correct your personal information;</li>
<li>Delete your personal information or deactivate your account;</li>
<li>Withdraw your consent;</li>
<li>File complaints or reports.</li>
</ol>
<p>To exercise these rights, please contact the Platform''s customer service.</p>
<h2>6. Protection of Minors</h2>
<p>The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.</p>
<h2>7. Changes to this Privacy Policy</h2>
<p>The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-09 00:00:00+00', 'Web 端隐私政策英文模板', 1, '2026-11-09 00:00:00+00', 1, '2026-11-09 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000111, 2091000000000000011, 'zh-CN', 1, 'v1.0', 'DaxPay 用户服务协议', '## 一、协议的接受

欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。

## 二、服务说明

本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。

## 三、用户账号

1. 您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。
2. 您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。
3. 如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。

## 四、用户行为规范

您承诺不利用本平台从事下列行为：

1. 违反国家法律法规的行为；
2. 侵犯他人合法权益的行为；
3. 虚假交易、洗钱、套现等违规支付行为；
4. 破坏本平台系统安全或干扰正常运行的行为；
5. 其他损害本平台或第三方权益的行为。

## 五、知识产权

本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。

## 六、免责声明

1. 因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。
2. 本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。
3. 对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。

## 七、协议的变更

本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。

## 八、适用法律与争议解决

本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。', '<h2>一、协议的接受</h2>
<p>欢迎使用 DaxPay 支付管理平台（以下简称"本平台"）。请您在使用本平台服务前，仔细阅读并充分理解本协议的全部内容。您点击"同意"或使用本平台服务，即表示您已阅读并接受本协议的全部条款，本协议即构成您与本平台之间具有法律约束力的协议。</p>
<h2>二、服务说明</h2>
<p>本平台为商户及运营管理人员提供支付交易管理、资金结算、订单查询、数据统计及相关增值服务。具体服务内容以本平台实际提供的为准。本平台保留对服务内容进行调整、升级或终止的权利。</p>
<h2>三、用户账号</h2>
<ol>
<li>您应使用真实、准确的信息注册和管理账号，并对账号及密码的安全负全部责任。</li>
<li>您不得将账号转让、出借给第三方使用，由此产生的一切责任由您自行承担。</li>
<li>如发现账号存在安全隐患或被未经授权使用，应立即通知本平台。</li>
</ol>
<h2>四、用户行为规范</h2>
<p>您承诺不利用本平台从事下列行为：</p>
<ol>
<li>违反国家法律法规的行为；</li>
<li>侵犯他人合法权益的行为；</li>
<li>虚假交易、洗钱、套现等违规支付行为；</li>
<li>破坏本平台系统安全或干扰正常运行的行为；</li>
<li>其他损害本平台或第三方权益的行为。</li>
</ol>
<h2>五、知识产权</h2>
<p>本平台的所有内容，包括但不限于文字、图片、软件、界面设计、程序代码等，其知识产权均归本平台所有。未经书面授权，您不得复制、转载、修改或将其用于其他商业用途。</p>
<h2>六、免责声明</h2>
<ol>
<li>因不可抗力、系统维护、网络故障等原因导致服务中断，本平台不承担责任。</li>
<li>本平台不对交易数据的完整性和准确性作出绝对保证，您应及时核对相关信息。</li>
<li>对于您因违反本协议或法律法规而产生的损失，本平台不承担责任。</li>
</ol>
<h2>七、协议的变更</h2>
<p>本平台有权根据法律法规及业务发展需要修改本协议，修改后的协议将在本平台公布。您继续使用服务即视为接受修改后的协议；如不同意，您应停止使用本平台服务。</p>
<h2>八、适用法律与争议解决</h2>
<p>本协议的订立、执行和解释适用中华人民共和国法律。因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向本平台所在地有管辖权的人民法院提起诉讼。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'App 端用户服务协议模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000112, 2091000000000000011, 'en-US', 1, 'v1.0', 'DaxPay Terms of Service', '## 1. Acceptance of Terms

Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.

## 2. Service Description

The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.

## 3. User Account

1. You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.
2. You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.
3. If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.

## 4. User Conduct

You agree not to use the Platform to engage in the following:

1. Acts that violate applicable laws and regulations;
2. Acts that infringe upon the lawful rights of others;
3. Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;
4. Acts that compromise the Platform''s system security or interfere with its normal operation;
5. Other acts that harm the rights of the Platform or any third party.

## 5. Intellectual Property

All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.

## 6. Disclaimer

1. The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.
2. The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.
3. The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.

## 7. Changes to the Agreement

The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.

## 8. Governing Law and Dispute Resolution

The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.', '<h2>1. Acceptance of Terms</h2>
<p>Welcome to the DaxPay Payment Management Platform ("the Platform"). Please read and fully understand all terms of this agreement before using the Platform''s services. By clicking "Agree" or using the Platform''s services, you acknowledge that you have read and accepted all terms of this agreement, which constitutes a legally binding contract between you and the Platform.</p>
<h2>2. Service Description</h2>
<p>The Platform provides merchants and operators with payment transaction management, fund settlement, order inquiry, data statistics, and related value-added services. The specific services are subject to the Platform''s actual offerings. The Platform reserves the right to adjust, upgrade, or terminate services.</p>
<h2>3. User Account</h2>
<ol>
<li>You shall register and manage your account with true and accurate information, and you are solely responsible for the security of your account and password.</li>
<li>You shall not transfer or lend your account to any third party. You shall bear all responsibilities arising therefrom.</li>
<li>If you discover any security risk or unauthorized use of your account, you shall notify the Platform immediately.</li>
</ol>
<h2>4. User Conduct</h2>
<p>You agree not to use the Platform to engage in the following:</p>
<ol>
<li>Acts that violate applicable laws and regulations;</li>
<li>Acts that infringe upon the lawful rights of others;</li>
<li>Fraudulent transactions, money laundering, cash-out, or other illicit payment activities;</li>
<li>Acts that compromise the Platform''s system security or interfere with its normal operation;</li>
<li>Other acts that harm the rights of the Platform or any third party.</li>
</ol>
<h2>5. Intellectual Property</h2>
<p>All content on the Platform, including but not limited to text, images, software, interface design, and source code, is owned by the Platform. Without written authorization, you may not copy, reproduce, modify, or use it for other commercial purposes.</p>
<h2>6. Disclaimer</h2>
<ol>
<li>The Platform is not liable for service interruptions caused by force majeure, system maintenance, or network failures.</li>
<li>The Platform does not guarantee the absolute completeness or accuracy of transaction data. You shall verify relevant information in a timely manner.</li>
<li>The Platform is not liable for any losses arising from your breach of this agreement or applicable laws.</li>
</ol>
<h2>7. Changes to the Agreement</h2>
<p>The Platform reserves the right to modify this agreement in accordance with laws, regulations, and business development. The modified agreement will be published on the Platform. Your continued use of the services constitutes acceptance of the modified agreement; if you disagree, you shall cease using the Platform''s services.</p>
<h2>8. Governing Law and Dispute Resolution</h2>
<p>The formation, performance, and interpretation of this agreement shall be governed by the laws of the People''s Republic of China. Disputes arising from this agreement shall first be resolved through friendly negotiation; if negotiation fails, either party may bring a lawsuit before a people''s court with jurisdiction at the Platform''s location.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'English template of the App terms of service', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000113, 2091000000000000012, 'zh-CN', 1, 'v1.0', 'DaxPay 隐私政策', 'DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。

## 一、信息收集

本平台在您使用服务过程中可能收集以下信息：

1. 账号信息：用户名、密码（加密存储）、角色信息；
2. 交易信息：订单数据、交易记录、资金流水；
3. 设备信息：设备标识、操作系统、网络状态；
4. 日志信息：登录时间、操作日志、访问记录。

## 二、信息使用

收集的信息将用于：

1. 提供支付管理与交易服务；
2. 身份验证与安全保障；
3. 数据统计与业务分析；
4. 风险控制与反欺诈；
5. 法律法规要求或监管需要。

## 三、信息共享

本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：

1. 获得您的明确同意；
2. 根据法律法规或有权机关的要求；
3. 与合作支付通道完成交易（仅限必要信息）；
4. 为维护本平台合法权益。

## 四、信息安全

本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。

## 五、用户权利

您对个人信息享有以下权利：

1. 查询、更正个人信息；
2. 删除个人信息或注销账号；
3. 撤回授权同意；
4. 投诉举报。

行使上述权利请联系本平台客服。

## 六、未成年人保护

本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。

## 七、隐私政策变更

本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。', '<p>DaxPay（以下简称"本平台"）高度重视用户隐私保护。本隐私政策说明本平台在您使用服务时如何收集、使用、共享和保护您的个人信息。请您仔细阅读本政策，使用本平台服务即表示您同意本政策所述内容。</p>
<h2>一、信息收集</h2>
<p>本平台在您使用服务过程中可能收集以下信息：</p>
<ol>
<li>账号信息：用户名、密码（加密存储）、角色信息；</li>
<li>交易信息：订单数据、交易记录、资金流水；</li>
<li>设备信息：设备标识、操作系统、网络状态；</li>
<li>日志信息：登录时间、操作日志、访问记录。</li>
</ol>
<h2>二、信息使用</h2>
<p>收集的信息将用于：</p>
<ol>
<li>提供支付管理与交易服务；</li>
<li>身份验证与安全保障；</li>
<li>数据统计与业务分析；</li>
<li>风险控制与反欺诈；</li>
<li>法律法规要求或监管需要。</li>
</ol>
<h2>三、信息共享</h2>
<p>本平台不会向第三方出售您的个人信息。在以下情形下，本平台可能共享您的信息：</p>
<ol>
<li>获得您的明确同意；</li>
<li>根据法律法规或有权机关的要求；</li>
<li>与合作支付通道完成交易（仅限必要信息）；</li>
<li>为维护本平台合法权益。</li>
</ol>
<h2>四、信息安全</h2>
<p>本平台采取行业通行的安全措施（包括数据加密、访问控制、安全审计等）保护您的信息安全。但请注意，互联网传输并非绝对安全，本平台不能保证信息传输的绝对安全性。</p>
<h2>五、用户权利</h2>
<p>您对个人信息享有以下权利：</p>
<ol>
<li>查询、更正个人信息；</li>
<li>删除个人信息或注销账号；</li>
<li>撤回授权同意；</li>
<li>投诉举报。</li>
</ol>
<p>行使上述权利请联系本平台客服。</p>
<h2>六、未成年人保护</h2>
<p>本平台不面向未成年人提供服务。如您为未成年人，请在监护人指导下使用，并确保已获得监护人同意。</p>
<h2>七、隐私政策变更</h2>
<p>本平台可能适时修订本隐私政策，更新后将在本平台公布。重大变更将通过通知方式告知您。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'App 端隐私政策模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000114, 2091000000000000012, 'en-US', 1, 'v1.0', 'DaxPay Privacy Policy', 'DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.

## 1. Information Collection

The Platform may collect the following information when you use our services:

1. Account information: username, password (encrypted), role information;
2. Transaction information: order data, transaction records, fund flow;
3. Device information: device identifier, operating system, network status;
4. Log information: login time, operation logs, access records.

## 2. Information Use

The collected information will be used for:

1. Providing payment management and transaction services;
2. Identity verification and security;
3. Data statistics and business analysis;
4. Risk control and anti-fraud;
5. Legal or regulatory requirements.

## 3. Information Sharing

The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:

1. With your explicit consent;
2. As required by laws, regulations, or competent authorities;
3. With partner payment channels to complete transactions (only necessary information);
4. To protect the Platform''s lawful rights.

## 4. Information Security

The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.

## 5. User Rights

You have the following rights regarding your personal information:

1. Access and correct your personal information;
2. Delete your personal information or deactivate your account;
3. Withdraw your consent;
4. File complaints or reports.

To exercise these rights, please contact the Platform''s customer service.

## 6. Protection of Minors

The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.

## 7. Changes to this Privacy Policy

The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.', '<p>DaxPay ("the Platform") takes user privacy seriously. This Privacy Policy explains how the Platform collects, uses, shares, and protects your personal information when you use our services. Please read this policy carefully. Using the Platform''s services indicates your agreement with this policy.</p>
<h2>1. Information Collection</h2>
<p>The Platform may collect the following information when you use our services:</p>
<ol>
<li>Account information: username, password (encrypted), role information;</li>
<li>Transaction information: order data, transaction records, fund flow;</li>
<li>Device information: device identifier, operating system, network status;</li>
<li>Log information: login time, operation logs, access records.</li>
</ol>
<h2>2. Information Use</h2>
<p>The collected information will be used for:</p>
<ol>
<li>Providing payment management and transaction services;</li>
<li>Identity verification and security;</li>
<li>Data statistics and business analysis;</li>
<li>Risk control and anti-fraud;</li>
<li>Legal or regulatory requirements.</li>
</ol>
<h2>3. Information Sharing</h2>
<p>The Platform will not sell your personal information to third parties. Under the following circumstances, the Platform may share your information:</p>
<ol>
<li>With your explicit consent;</li>
<li>As required by laws, regulations, or competent authorities;</li>
<li>With partner payment channels to complete transactions (only necessary information);</li>
<li>To protect the Platform''s lawful rights.</li>
</ol>
<h2>4. Information Security</h2>
<p>The Platform adopts industry-standard security measures (including data encryption, access control, and security audits) to protect your information. However, please note that internet transmission is not absolutely secure, and the Platform cannot guarantee absolute security of information transmission.</p>
<h2>5. User Rights</h2>
<p>You have the following rights regarding your personal information:</p>
<ol>
<li>Access and correct your personal information;</li>
<li>Delete your personal information or deactivate your account;</li>
<li>Withdraw your consent;</li>
<li>File complaints or reports.</li>
</ol>
<p>To exercise these rights, please contact the Platform''s customer service.</p>
<h2>6. Protection of Minors</h2>
<p>The Platform does not provide services to minors. If you are a minor, please use the Platform under the guidance of a guardian and ensure you have obtained the guardian''s consent.</p>
<h2>7. Changes to this Privacy Policy</h2>
<p>The Platform may revise this Privacy Policy from time to time. The updated policy will be published on the Platform. Significant changes will be communicated to you via notifications.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'English template of the App privacy policy', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000115, 2091000000000000013, 'zh-CN', 1, 'v1.0', 'DaxPay 第三方信息共享清单', 'DaxPay（以下简称“本平台”）根据适用法律法规的要求制定本第三方信息共享清单，向您说明本平台对外共享个人信息的情形与范围。本清单是《DaxPay 隐私政策》的组成部分，请您与隐私政策一并阅读。

## 一、共享的基本原则

1. 基于正当、合法、必要的原则，仅共享实现服务目的所必需的个人信息；
2. 事先获得您的授权同意或符合法律法规规定的其他情形；
3. 与信息接收方约定处理目的、处理方式、个人信息种类和保护措施，并对其处理活动进行监督。

## 二、支付通道服务商

1. 共享对象：微信支付、支付宝、银联等持牌支付机构；
2. 共享内容：订单号、交易金额、商户编号、支付时间等交易必要信息；
3. 共享目的：完成支付交易、资金结算与对账；
4. 共享方式：因业务功能所必需，经加密接口传输。

## 三、短信与消息通知服务商

1. 共享对象：本平台合作的短信、消息推送服务商；
2. 共享内容：手机号码、验证码内容、通知文案；
3. 共享目的：向商户及用户发送登录验证、交易与安全通知；
4. 共享方式：因业务功能所必需，经加密接口传输。

## 四、云服务与安全服务商

1. 共享对象：本平台合作的云基础设施与安全服务提供商；
2. 共享内容：网络配置、安全防护所需的必要技术信息；
3. 共享目的：保障系统稳定运行与信息安全；
4. 共享方式：因系统运行所必需，在受控环境内处理。

## 五、法律法规规定的情形

1. 根据法律法规、司法机关或有权机关的强制要求；
2. 为订立、履行合同所必需；
3. 为维护本平台或第三方的合法权益所必需。

## 六、清单的更新

本平台可能根据业务变化适时更新本清单，更新后将在本平台公布。如共享目的、方式或范围发生重大变化，本平台将以适当方式告知您并再次取得您的同意。', '<p>DaxPay（以下简称“本平台”）根据适用法律法规的要求制定本第三方信息共享清单，向您说明本平台对外共享个人信息的情形与范围。本清单是《DaxPay 隐私政策》的组成部分，请您与隐私政策一并阅读。</p>
<h2>一、共享的基本原则</h2>
<ol>
<li>基于正当、合法、必要的原则，仅共享实现服务目的所必需的个人信息；</li>
<li>事先获得您的授权同意或符合法律法规规定的其他情形；</li>
<li>与信息接收方约定处理目的、处理方式、个人信息种类和保护措施，并对其处理活动进行监督。</li>
</ol>
<h2>二、支付通道服务商</h2>
<ol>
<li>共享对象：微信支付、支付宝、银联等持牌支付机构；</li>
<li>共享内容：订单号、交易金额、商户编号、支付时间等交易必要信息；</li>
<li>共享目的：完成支付交易、资金结算与对账；</li>
<li>共享方式：因业务功能所必需，经加密接口传输。</li>
</ol>
<h2>三、短信与消息通知服务商</h2>
<ol>
<li>共享对象：本平台合作的短信、消息推送服务商；</li>
<li>共享内容：手机号码、验证码内容、通知文案；</li>
<li>共享目的：向商户及用户发送登录验证、交易与安全通知；</li>
<li>共享方式：因业务功能所必需，经加密接口传输。</li>
</ol>
<h2>四、云服务与安全服务商</h2>
<ol>
<li>共享对象：本平台合作的云基础设施与安全服务提供商；</li>
<li>共享内容：网络配置、安全防护所需的必要技术信息；</li>
<li>共享目的：保障系统稳定运行与信息安全；</li>
<li>共享方式：因系统运行所必需，在受控环境内处理。</li>
</ol>
<h2>五、法律法规规定的情形</h2>
<ol>
<li>根据法律法规、司法机关或有权机关的强制要求；</li>
<li>为订立、履行合同所必需；</li>
<li>为维护本平台或第三方的合法权益所必需。</li>
</ol>
<h2>六、清单的更新</h2>
<p>本平台可能根据业务变化适时更新本清单，更新后将在本平台公布。如共享目的、方式或范围发生重大变化，本平台将以适当方式告知您并再次取得您的同意。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'Web 端第三方信息共享清单模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000116, 2091000000000000013, 'en-US', 1, 'v1.0', 'DaxPay Third-Party Information Sharing List', 'DaxPay ("the Platform") publishes this Third-Party Information Sharing List in accordance with applicable laws and regulations to explain the circumstances and scope in which the Platform shares personal information with third parties. This list forms an integral part of the DaxPay Privacy Policy and should be read together with it.

## 1. Basic Principles of Sharing

1. Personal information is shared only to the extent necessary for the service purpose, based on legitimate, lawful, and necessary grounds;
2. Your prior consent is obtained, unless otherwise provided by laws and regulations;
3. The Platform agrees with recipients on the processing purpose, processing method, categories of personal information, and protection measures, and supervises their processing activities.

## 2. Payment Channel Providers

1. Recipients: licensed payment institutions such as WeChat Pay, Alipay, and UnionPay;
2. Information shared: order numbers, transaction amounts, merchant identifiers, payment time, and other information necessary for transactions;
3. Purpose: completing payment transactions, fund settlement, and reconciliation;
4. Method: necessary for the business function, transmitted via encrypted interfaces.

## 3. SMS and Messaging Service Providers

1. Recipients: SMS and push notification service providers cooperating with the Platform;
2. Information shared: mobile phone numbers, verification code content, and notification text;
3. Purpose: sending login verification, transaction, and security notifications to merchants and users;
4. Method: necessary for the business function, transmitted via encrypted interfaces.

## 4. Cloud and Security Service Providers

1. Recipients: cloud infrastructure and security service providers cooperating with the Platform;
2. Information shared: network configurations and necessary technical information for security protection;
3. Purpose: ensuring stable system operation and information security;
4. Method: necessary for system operation, processed within a controlled environment.

## 5. Circumstances Required by Laws and Regulations

1. Mandatory requirements of laws and regulations, judicial authorities, or competent authorities;
2. Necessary for the conclusion or performance of a contract;
3. Necessary to protect the lawful rights and interests of the Platform or third parties.

## 6. Updates to This List

The Platform may update this list from time to time according to business changes, and the updated list will be published on the Platform. If there are significant changes to the purpose, method, or scope of sharing, the Platform will inform you in an appropriate manner and obtain your consent again.', '<p>DaxPay ("the Platform") publishes this Third-Party Information Sharing List in accordance with applicable laws and regulations to explain the circumstances and scope in which the Platform shares personal information with third parties. This list forms an integral part of the DaxPay Privacy Policy and should be read together with it.</p>
<h2>1. Basic Principles of Sharing</h2>
<ol>
<li>Personal information is shared only to the extent necessary for the service purpose, based on legitimate, lawful, and necessary grounds;</li>
<li>Your prior consent is obtained, unless otherwise provided by laws and regulations;</li>
<li>The Platform agrees with recipients on the processing purpose, processing method, categories of personal information, and protection measures, and supervises their processing activities.</li>
</ol>
<h2>2. Payment Channel Providers</h2>
<ol>
<li>Recipients: licensed payment institutions such as WeChat Pay, Alipay, and UnionPay;</li>
<li>Information shared: order numbers, transaction amounts, merchant identifiers, payment time, and other information necessary for transactions;</li>
<li>Purpose: completing payment transactions, fund settlement, and reconciliation;</li>
<li>Method: necessary for the business function, transmitted via encrypted interfaces.</li>
</ol>
<h2>3. SMS and Messaging Service Providers</h2>
<ol>
<li>Recipients: SMS and push notification service providers cooperating with the Platform;</li>
<li>Information shared: mobile phone numbers, verification code content, and notification text;</li>
<li>Purpose: sending login verification, transaction, and security notifications to merchants and users;</li>
<li>Method: necessary for the business function, transmitted via encrypted interfaces.</li>
</ol>
<h2>4. Cloud and Security Service Providers</h2>
<ol>
<li>Recipients: cloud infrastructure and security service providers cooperating with the Platform;</li>
<li>Information shared: network configurations and necessary technical information for security protection;</li>
<li>Purpose: ensuring stable system operation and information security;</li>
<li>Method: necessary for system operation, processed within a controlled environment.</li>
</ol>
<h2>5. Circumstances Required by Laws and Regulations</h2>
<ol>
<li>Mandatory requirements of laws and regulations, judicial authorities, or competent authorities;</li>
<li>Necessary for the conclusion or performance of a contract;</li>
<li>Necessary to protect the lawful rights and interests of the Platform or third parties.</li>
</ol>
<h2>6. Updates to This List</h2>
<p>The Platform may update this list from time to time according to business changes, and the updated list will be published on the Platform. If there are significant changes to the purpose, method, or scope of sharing, the Platform will inform you in an appropriate manner and obtain your consent again.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'English template of the third-party information sharing list', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000117, 2091000000000000014, 'zh-CN', 1, 'v1.0', 'DaxPay 未成年人隐私说明', 'DaxPay（以下简称“本平台”）高度重视未成年人个人信息的保护。本说明依据适用法律法规制定，是《DaxPay 隐私政策》的组成部分，向您说明本平台处理未成年人个人信息的原则、方式与保护措施。

## 一、适用范围

本说明适用于未满十八周岁的未成年人。本平台面向商户及运营管理人员提供服务，不以未成年人为目标用户；如未成年人确需使用本平台服务，应在监护人指导下进行。

## 二、监护人同意

1. 未成年人使用本平台服务前，应由其监护人阅读并同意本说明及《DaxPay 隐私政策》；
2. 监护人有权拒绝、撤回同意或要求删除未成年人的个人信息；
3. 本平台发现未经监护人同意处理未成年人个人信息的，将尽快删除相关信息。

## 三、信息的收集与使用

1. 本平台仅收集实现服务目的所必需的未成年人个人信息；
2. 不会将未成年人个人信息用于个性化推荐或营销目的；
3. 不会公开未成年人个人信息，或向不必要的第三方提供。

## 四、信息保护措施

本平台采取加密传输、访问控制、安全审计等技术与制度措施保护未成年人个人信息，防止信息泄露、篡改、丢失。发生或可能发生信息安全事件的，本平台将及时启动应急预案并告知监护人。

## 五、监护人权利

监护人有权查询、更正、删除未成年人个人信息，并可投诉举报。行使上述权利请联系本平台客服，本平台将及时处理并反馈。

## 六、说明的更新

本平台可能适时修订本说明，更新后将在本平台公布。重大变更将通过适当方式告知监护人。', '<p>DaxPay（以下简称“本平台”）高度重视未成年人个人信息的保护。本说明依据适用法律法规制定，是《DaxPay 隐私政策》的组成部分，向您说明本平台处理未成年人个人信息的原则、方式与保护措施。</p>
<h2>一、适用范围</h2>
<p>本说明适用于未满十八周岁的未成年人。本平台面向商户及运营管理人员提供服务，不以未成年人为目标用户；如未成年人确需使用本平台服务，应在监护人指导下进行。</p>
<h2>二、监护人同意</h2>
<ol>
<li>未成年人使用本平台服务前，应由其监护人阅读并同意本说明及《DaxPay 隐私政策》；</li>
<li>监护人有权拒绝、撤回同意或要求删除未成年人的个人信息；</li>
<li>本平台发现未经监护人同意处理未成年人个人信息的，将尽快删除相关信息。</li>
</ol>
<h2>三、信息的收集与使用</h2>
<ol>
<li>本平台仅收集实现服务目的所必需的未成年人个人信息；</li>
<li>不会将未成年人个人信息用于个性化推荐或营销目的；</li>
<li>不会公开未成年人个人信息，或向不必要的第三方提供。</li>
</ol>
<h2>四、信息保护措施</h2>
<p>本平台采取加密传输、访问控制、安全审计等技术与制度措施保护未成年人个人信息，防止信息泄露、篡改、丢失。发生或可能发生信息安全事件的，本平台将及时启动应急预案并告知监护人。</p>
<h2>五、监护人权利</h2>
<p>监护人有权查询、更正、删除未成年人个人信息，并可投诉举报。行使上述权利请联系本平台客服，本平台将及时处理并反馈。</p>
<h2>六、说明的更新</h2>
<p>本平台可能适时修订本说明，更新后将在本平台公布。重大变更将通过适当方式告知监护人。</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'Web 端未成年人隐私说明模板，可在运营端系统管理-用户协议中编辑调整', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);
INSERT INTO public.base_user_protocol_version (id, protocol_id, language, version_no, version_label, title, content, content_html, content_format, status, effective_time, summary, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (2091000000000000118, 2091000000000000014, 'en-US', 1, 'v1.0', 'DaxPay Children''s Privacy Statement', 'DaxPay ("the Platform") attaches great importance to the protection of personal information of minors. This statement is formulated in accordance with applicable laws and regulations and forms an integral part of the DaxPay Privacy Policy. It explains the principles, methods, and protection measures adopted by the Platform for processing personal information of minors.

## 1. Scope of Application

This statement applies to minors under the age of eighteen. The Platform serves merchants and operations management personnel and does not target minors as users. If a minor does need to use the services of the Platform, such use should take place under the guidance of a guardian.

## 2. Guardian Consent

1. Before a minor uses the services of the Platform, the guardian should read and agree to this statement and the DaxPay Privacy Policy;
2. The guardian has the right to refuse or withdraw consent, or to request deletion of the personal information of the minor;
3. If the Platform discovers that personal information of a minor is processed without guardian consent, it will delete the relevant information as soon as possible.

## 3. Collection and Use of Information

1. The Platform collects only the personal information of minors that is necessary for the service purpose;
2. Such information will not be used for personalized recommendations or marketing purposes;
3. Such information will not be made public or shared with unnecessary third parties.

## 4. Information Protection Measures

The Platform adopts technical and institutional measures such as encrypted transmission, access control, and security audits to protect the personal information of minors from leakage, tampering, and loss. In the event of an actual or potential information security incident, the Platform will promptly activate its contingency plan and inform the guardian.

## 5. Guardian Rights

Guardians have the right to query, correct, and delete the personal information of minors, and to file complaints and reports. To exercise these rights, please contact the customer service of the Platform, which will process and respond promptly.

## 6. Updates to This Statement

The Platform may revise this statement from time to time, and the updated version will be published on the Platform. Significant changes will be communicated to guardians in an appropriate manner.', '<p>DaxPay ("the Platform") attaches great importance to the protection of personal information of minors. This statement is formulated in accordance with applicable laws and regulations and forms an integral part of the DaxPay Privacy Policy. It explains the principles, methods, and protection measures adopted by the Platform for processing personal information of minors.</p>
<h2>1. Scope of Application</h2>
<p>This statement applies to minors under the age of eighteen. The Platform serves merchants and operations management personnel and does not target minors as users. If a minor does need to use the services of the Platform, such use should take place under the guidance of a guardian.</p>
<h2>2. Guardian Consent</h2>
<ol>
<li>Before a minor uses the services of the Platform, the guardian should read and agree to this statement and the DaxPay Privacy Policy;</li>
<li>The guardian has the right to refuse or withdraw consent, or to request deletion of the personal information of the minor;</li>
<li>If the Platform discovers that personal information of a minor is processed without guardian consent, it will delete the relevant information as soon as possible.</li>
</ol>
<h2>3. Collection and Use of Information</h2>
<ol>
<li>The Platform collects only the personal information of minors that is necessary for the service purpose;</li>
<li>Such information will not be used for personalized recommendations or marketing purposes;</li>
<li>Such information will not be made public or shared with unnecessary third parties.</li>
</ol>
<h2>4. Information Protection Measures</h2>
<p>The Platform adopts technical and institutional measures such as encrypted transmission, access control, and security audits to protect the personal information of minors from leakage, tampering, and loss. In the event of an actual or potential information security incident, the Platform will promptly activate its contingency plan and inform the guardian.</p>
<h2>5. Guardian Rights</h2>
<p>Guardians have the right to query, correct, and delete the personal information of minors, and to file complaints and reports. To exercise these rights, please contact the customer service of the Platform, which will process and respond promptly.</p>
<h2>6. Updates to This Statement</h2>
<p>The Platform may revise this statement from time to time, and the updated version will be published on the Platform. Significant changes will be communicated to guardians in an appropriate manner.</p>', 'MARKDOWN', 'PUBLISHED', '2026-11-10 00:00:00+00', 'English template of the children''s privacy statement', 1, '2026-11-10 00:00:00+00', 1, '2026-11-10 00:00:00+00', 0, false);

--
-- Data for Name: iam_perm_code; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000601, 'system:notify:message:view', 'system:notify:message', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-11-17 00:00:00+00', '2026-11-17 00:00:00+00', 'perm.system:notify:message:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000602, 'system:notify:message:manage', 'system:notify:message', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-11-17 00:00:00+00', '2026-11-17 00:00:00+00', 'perm.system:notify:message:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080304418086137856, 'payment:wx:mch-app:manage', 'payment:wx:mch-app', true, NULL, 1, 1, 0, false, '2026-07-23 14:49:58.118592+00', '2026-07-23 14:49:58.125608+00', 'perm.payment:wx:mch-app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080304418371350528, 'payment:wx:mch-app:view', 'payment:wx:mch-app', true, NULL, 1, 1, 0, false, '2026-07-23 14:49:58.183146+00', '2026-07-23 14:49:58.183146+00', 'perm.payment:wx:mch-app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080304418371350529, 'payment:wx:platform-app:manage', 'payment:wx:platform-app', true, NULL, 1, 1, 0, false, '2026-07-23 14:49:58.183662+00', '2026-07-23 14:49:58.183662+00', 'perm.payment:wx:platform-app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080304418371350530, 'payment:wx:platform-app:view', 'payment:wx:platform-app', true, NULL, 1, 1, 0, false, '2026-07-23 14:49:58.184182+00', '2026-07-23 14:49:58.184182+00', 'perm.payment:wx:platform-app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2096121916372000100, 'trade:alloc:export', 'trade:alloc', true, NULL, 1, 1, 0, false, '2026-12-19 08:49:37.037493+00', '2026-12-19 08:49:37.037493+00', 'perm.trade:alloc:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000001, 'trade:transfer:view', 'trade:transfer', true, NULL, 1, 1, 0, false, '2026-08-05 12:13:20.611224+00', '2026-08-05 12:13:20.611224+00', 'perm.trade:transfer:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000002, 'trade:transfer:manage', 'trade:transfer', true, NULL, 1, 1, 0, false, '2026-08-05 12:13:20.613805+00', '2026-08-05 12:13:20.613805+00', 'perm.trade:transfer:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000003, 'system:notify:mail-record:resend', 'system:notify:mail-record', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-27 04:10:39.751763+00', '2026-08-27 04:10:39.751763+00', 'perm.system:notify:mail-record:resend');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000001, 'system:notify:mail-record:view', 'system:notify:mail-record', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-27 04:10:39.751763+00', '2026-08-27 04:10:39.751763+00', 'perm.system:notify:mail-record:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2076548114998755328, 'channel:app:manage', 'channel:app', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-13 06:03:45.674956+00', '2026-07-15 03:59:23.658548+00', 'perm.channel:app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2076548115791478784, 'channel:app:view', 'channel:app', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-13 06:03:45.8603+00', '2026-07-15 03:59:23.675708+00', 'perm.channel:app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264909631489, 'channel:merchant:manage', 'channel:merchant', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.37159+00', '2026-07-15 03:59:23.675708+00', 'perm.channel:merchant:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000002, 'system:notify:mail-record:manage', 'system:notify:mail-record', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-27 04:10:39.751763+00', '2026-08-27 04:10:39.751763+00', 'perm.system:notify:mail-record:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264913825792, 'channel:merchant:view', 'channel:merchant', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.372587+00', '2026-07-15 03:59:23.675708+00', 'perm.channel:merchant:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264922214401, 'develop:sign:view', 'develop:sign', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.374587+00', '2026-07-15 03:59:23.677216+00', 'perm.develop:sign:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264930603008, 'develop:trade:sign', 'develop:trade', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.37609+00', '2026-07-15 03:59:23.678223+00', 'perm.develop:trade:sign');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264934797312, 'develop:trade:view', 'develop:trade', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.377094+00', '2026-07-15 03:59:23.678223+00', 'perm.develop:trade:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264964157440, 'iam:menu:manage', 'iam:menu', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.384096+00', '2026-07-15 03:59:23.680223+00', 'perm.iam:menu:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264964157441, 'iam:menu:view', 'iam:menu', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.384096+00', '2026-07-15 03:59:23.680223+00', 'perm.iam:menu:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000004, 'system:platform-config:test', 'system:platform-config', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-27 04:10:39.751763+00', '2026-08-27 04:10:39.751763+00', 'perm.system:platform-config:test');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2098261722194448384, 'system:file:manage', 'system:file', true, NULL, 1, 1, 0, false, '2026-09-11 04:05:53.045777+00', '2026-09-11 04:05:53.045777+00', 'perm.system:file:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000710, 'merchant:file:manage', 'merchant:file', true, NULL, 1, 1, 0, false, '2026-10-19 12:00:00+00', '2026-10-19 12:00:00+00', 'perm.merchant:file:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264968351744, 'iam:role:manage', 'iam:role', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.385095+00', '2026-07-15 03:59:23.681729+00', 'perm.iam:role:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568466990313472, 'payment:risk:blacklist:manage', 'payment:risk:blacklist', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.546135+00', '2026-07-16 01:38:16.553159+00', 'perm.payment:risk:blacklist:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568467208417280, 'payment:risk:blacklist:view', 'payment:risk:blacklist', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.59627+00', '2026-07-16 01:38:16.59627+00', 'perm.payment:risk:blacklist:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2096121917350000100, 'system:job:view', 'system:job', true, NULL, 1, 1, 0, false, '2026-12-19 09:36:13.957189+00', '2026-12-19 09:36:13.957189+00', 'perm.system:job:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568467216805888, 'payment:risk:hit:view', 'payment:risk:hit', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.597278+00', '2026-07-16 01:38:16.597278+00', 'perm.payment:risk:hit:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568467221000192, 'system:sensitive-word-hit:view', 'system:sensitive-word-hit', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.598278+00', '2026-07-16 01:38:16.598278+00', 'perm.system:sensitive-word-hit:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568467221000193, 'system:sensitive-word:manage', 'system:sensitive-word', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.598278+00', '2026-07-16 01:38:16.598278+00', 'perm.system:sensitive-word:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568467225194496, 'system:sensitive-word:view', 'system:sensitive-word', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-16 01:38:16.599276+00', '2026-07-16 01:38:16.599276+00', 'perm.system:sensitive-word:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080921585542385664, 'merchant:alipay-isv-auth:manage', 'merchant:alipay-isv-auth', true, NULL, 1, 1, 0, false, '2026-07-25 07:42:22.305327+00', '2026-07-25 07:42:22.309867+00', 'perm.merchant:alipay-isv-auth:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2080921585609494528, 'merchant:alipay-isv-auth:view', 'merchant:alipay-isv-auth', true, NULL, 1, 1, 0, false, '2026-07-25 07:42:22.31989+00', '2026-07-25 07:42:22.31989+00', 'perm.merchant:alipay-isv-auth:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568468000000001, 'payment:risk:security:manage', 'payment:risk:security', true, '', 1, 1, 0, false, '2026-08-06 01:05:45.386753+00', '2026-08-06 01:05:45.386753+00', 'perm.payment:risk:security:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077568468000000002, 'payment:risk:security:view', 'payment:risk:security', true, '', 1, 1, 0, false, '2026-08-06 01:05:45.389564+00', '2026-08-06 01:05:45.389564+00', 'perm.payment:risk:security:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2092881952623484928, 'merchant:user:assign-role', 'merchant:user', true, NULL, 1, 1, 0, false, '2026-08-27 07:48:36.029839+00', '2026-08-27 07:48:36.029839+00', 'perm.merchant:user:assign-role');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2092881952648650752, 'merchant:user:manage', 'merchant:user', true, NULL, 1, 1, 0, false, '2026-08-27 07:48:36.034343+00', '2026-08-27 07:48:36.034343+00', 'perm.merchant:user:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2092881952648650753, 'merchant:user:reset-password', 'merchant:user', true, NULL, 1, 1, 0, false, '2026-08-27 07:48:36.034343+00', '2026-08-27 07:48:36.034343+00', 'perm.merchant:user:reset-password');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265018683392, 'payment:config:product-config:manage', 'payment:config:product-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.397109+00', '2026-07-15 03:59:23.695427+00', 'perm.payment:config:product-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265022877696, 'payment:config:product-config:view', 'payment:config:product-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.398114+00', '2026-07-15 03:59:23.696424+00', 'perm.payment:config:product-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2092881952648650754, 'merchant:user:status', 'merchant:user', true, NULL, 1, 1, 0, false, '2026-08-27 07:48:36.034343+00', '2026-08-27 07:48:36.034343+00', 'perm.merchant:user:status');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2092881952648650755, 'merchant:user:view', 'merchant:user', true, NULL, 1, 1, 0, false, '2026-08-27 07:48:36.034343+00', '2026-08-27 07:48:36.034343+00', 'perm.merchant:user:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000003, 'trade:fund:export', 'trade:fund', true, NULL, 1, 1, 0, false, '2026-09-15 00:00:00+00', '2026-09-15 00:00:00+00', 'perm.trade:fund:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000004, 'trade:order:export', 'trade:order', true, NULL, 1, 1, 0, false, '2026-09-15 00:00:00+00', '2026-09-15 00:00:00+00', 'perm.trade:order:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000005, 'trade:gateway-order:export', 'trade:gateway-order', true, NULL, 1, 1, 0, false, '2026-09-15 00:00:00+00', '2026-09-15 00:00:00+00', 'perm.trade:gateway-order:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000006, 'trade:refund:export', 'trade:refund', true, NULL, 1, 1, 0, false, '2026-09-15 00:00:00+00', '2026-09-15 00:00:00+00', 'perm.trade:refund:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2083000000000000007, 'trade:fund-flow:export', 'trade:fund-flow', true, NULL, 1, 1, 0, false, '2026-09-15 00:00:00+00', '2026-09-15 00:00:00+00', 'perm.trade:fund-flow:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002001, 'device:virtual:view', 'device:virtual', true, '虚拟设备查看权限码(与 @PermCode 注解一致, 固定ID种子)', 1, 1, 0, false, '2026-10-24 00:00:00+00', '2026-10-24 00:00:00+00', 'perm.device:virtual:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002002, 'device:virtual:manage', 'device:virtual', true, '虚拟设备管理权限码(与 @PermCode 注解一致, 固定ID种子)', 1, 1, 0, false, '2026-10-24 00:00:00+00', '2026-10-24 00:00:00+00', 'perm.device:virtual:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002010, 'merchant:log:login:view', 'merchant:log:login', true, '商户端登录日志查看权限码(固定ID种子)', 1, 1, 0, false, '2026-11-09 00:00:00+00', '2026-11-09 00:00:00+00', 'perm.merchant:log:login:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002011, 'merchant:log:operate:view', 'merchant:log:operate', true, '商户端操作日志查看权限码(固定ID种子)', 1, 1, 0, false, '2026-11-09 00:00:00+00', '2026-11-09 00:00:00+00', 'perm.merchant:log:operate:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2078479091642855424, 'develop:gateway:sign', 'develop:gateway', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-18 13:56:46.379702+00', '2026-07-18 13:56:46.383702+00', 'perm.develop:gateway:sign');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2078479091684798466, 'system:log:unipay:manage', 'system:log:unipay', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-18 13:56:46.388212+00', '2026-07-18 13:56:46.388212+00', 'perm.system:log:unipay:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2078479091688992768, 'system:log:unipay:view', 'system:log:unipay', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-18 13:56:46.389213+00', '2026-07-18 13:56:46.389213+00', 'perm.system:log:unipay:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002012, 'system:ai-config:view', 'system:ai-config', true, '固定ID种子', 1, 1, 0, false, '2026-11-19 05:16:07.960864+00', '2026-11-19 08:30:18.102652+00', 'perm.system:ai-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002013, 'system:ai-config:manage', 'system:ai-config', true, '固定ID种子', 1, 1, 0, false, '2026-11-19 05:16:07.960864+00', '2026-11-19 08:30:18.102652+00', 'perm.system:ai-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000002014, 'plugin:ai:view', 'plugin:ai', true, '固定ID种子', 1, 1, 0, false, '2026-11-19 05:16:07.960864+00', '2026-11-19 08:30:18.102652+00', 'perm.plugin:ai:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075452237802512384, 'develop:auth:view', 'develop:auth', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-10 05:29:08.191101+00', '2026-07-15 03:59:23.677216+00', 'perm.develop:auth:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075452238549098496, 'device:qrcode:manage', 'device:qrcode', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-10 05:29:08.365787+00', '2026-07-15 03:59:23.679227+00', 'perm.device:qrcode:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075452238553292800, 'device:qrcode:view', 'device:qrcode', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-10 05:29:08.367792+00', '2026-07-15 03:59:23.679227+00', 'perm.device:qrcode:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075452238557487104, 'iam:social:manage', 'iam:social', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-10 05:29:08.367792+00', '2026-07-15 03:59:23.682738+00', 'perm.iam:social:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075452238561681408, 'iam:social:view', 'iam:social', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-10 05:29:08.368793+00', '2026-07-15 03:59:23.683738+00', 'perm.iam:social:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124980798255104, 'payment:douyin:mch-app:manage', 'payment:douyin:mch-app', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.093134+00', '2026-07-28 15:24:14.099644+00', 'perm.payment:douyin:mch-app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981007970304, 'payment:douyin:mch-app:view', 'payment:douyin:mch-app', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.140188+00', '2026-07-28 15:24:14.140188+00', 'perm.payment:douyin:mch-app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981007970305, 'payment:douyin:platform-app:manage', 'payment:douyin:platform-app', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.140188+00', '2026-07-28 15:24:14.140188+00', 'perm.payment:douyin:platform-app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075051483223699456, 'merchant:wx-verify:manage', 'merchant:wx-verify', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-07-09 02:56:40.852181+00', '2026-07-15 03:59:23.694425+00', 'perm.merchant:wx-verify:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981012164608, 'payment:douyin:platform-app:view', 'payment:douyin:platform-app', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.141188+00', '2026-07-28 15:24:14.141188+00', 'perm.payment:douyin:platform-app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981012164609, 'plugin:easypay-order:manage', 'plugin:easypay-order', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.141188+00', '2026-07-28 15:24:14.141188+00', 'perm.plugin:easypay-order:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981012164610, 'plugin:easypay-order:view', 'plugin:easypay-order', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.141188+00', '2026-07-28 15:24:14.141188+00', 'perm.plugin:easypay-order:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981016358912, 'plugin:easypay-refund:manage', 'plugin:easypay-refund', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.142188+00', '2026-07-28 15:24:14.142188+00', 'perm.plugin:easypay-refund:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082124981016358913, 'plugin:easypay-refund:view', 'plugin:easypay-refund', true, NULL, 1, 1, 0, false, '2026-07-28 15:24:14.142188+00', '2026-07-28 15:24:14.142188+00', 'perm.plugin:easypay-refund:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000557, 'system:notify:mail-template:view', 'system:notify:mail-template', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-10-05 00:00:00+00', '2026-10-05 00:00:00+00', 'perm.system:notify:mail-template:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000558, 'system:notify:mail-template:manage', 'system:notify:mail-template', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-10-05 00:00:00+00', '2026-10-05 00:00:00+00', 'perm.system:notify:mail-template:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000559, 'system:notify:mail-template:test', 'system:notify:mail-template', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-10-05 00:00:00+00', '2026-10-05 00:00:00+00', 'perm.system:notify:mail-template:test');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000401, 'trade:complaint:view', 'trade:complaint', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', 'perm.trade:complaint:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000402, 'trade:complaint:manage', 'trade:complaint', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', 'perm.trade:complaint:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2078486217727614976, 'merchant:terminal:manage', 'merchant:terminal', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-18 14:25:05.372949+00', '2026-07-18 14:25:05.380456+00', 'perm.merchant:terminal:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2078486217954107392, 'merchant:terminal:view', 'merchant:terminal', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-18 14:25:05.423491+00', '2026-07-18 14:25:05.423491+00', 'perm.merchant:terminal:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082636699320639488, 'payment:config:mobile-app:manage', 'payment:config:mobile-app', true, NULL, 1, 1, 0, false, '2026-07-30 01:17:37.296213+00', '2026-07-30 01:17:37.304726+00', 'perm.payment:config:mobile-app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082636699480023040, 'payment:config:mobile-app:view', 'payment:config:mobile-app', true, NULL, 1, 1, 0, false, '2026-07-30 01:17:37.331264+00', '2026-07-30 01:17:37.331264+00', 'perm.payment:config:mobile-app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2089898876290093056, 'trade:alloc:manage', 'trade:alloc', true, NULL, 1, 1, 0, false, '2026-08-19 02:14:55.208677+00', '2026-08-19 02:14:55.208677+00', 'perm.trade:alloc:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077241592518934528, 'merchant:easypay:manage', 'merchant:easypay', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-15 03:59:23.599356+00', '2026-07-15 03:59:23.604361+00', 'perm.merchant:easypay:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2077241592707678208, 'merchant:easypay:view', 'merchant:easypay', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-15 03:59:23.641499+00', '2026-07-15 03:59:23.6425+00', 'perm.merchant:easypay:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264968351745, 'iam:role:view', 'iam:role', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.385095+00', '2026-07-15 03:59:23.682738+00', 'perm.iam:role:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264976740352, 'iam:user:assign-role', 'iam:user', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.387603+00', '2026-07-15 03:59:23.683738+00', 'perm.iam:user:assign-role');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264976740353, 'iam:user:manage', 'iam:user', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.387603+00', '2026-07-15 03:59:23.684738+00', 'perm.iam:user:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264980934656, 'iam:user:reset-password', 'iam:user', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.388603+00', '2026-07-15 03:59:23.684738+00', 'perm.iam:user:reset-password');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264980934657, 'iam:user:status', 'iam:user', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.388603+00', '2026-07-15 03:59:23.684738+00', 'perm.iam:user:status');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264985128960, 'iam:user:view', 'iam:user', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.389603+00', '2026-07-15 03:59:23.686245+00', 'perm.iam:user:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264985128961, 'merchant:app:manage', 'merchant:app', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-06-27 13:30:13.389603+00', '2026-07-15 03:59:23.686883+00', 'perm.merchant:app:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264989323264, 'merchant:app:route:manage', 'merchant:app:route', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.390603+00', '2026-07-15 03:59:23.687398+00', 'perm.merchant:app:route:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264989323265, 'merchant:app:route:view', 'merchant:app:route', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.390603+00', '2026-07-15 03:59:23.687398+00', 'perm.merchant:app:route:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264993517568, 'merchant:app:view', 'merchant:app', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-06-27 13:30:13.391603+00', '2026-07-15 03:59:23.687398+00', 'perm.merchant:app:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264993517569, 'merchant:credential:manage', 'merchant:credential', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-06-27 13:30:13.391603+00', '2026-07-15 03:59:23.688908+00', 'perm.merchant:credential:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264997711872, 'merchant:credential:view', 'merchant:credential', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-06-27 13:30:13.392603+00', '2026-07-15 03:59:23.688908+00', 'perm.merchant:credential:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075845892346347520, 'merchant:gateway-cashier:manage', 'merchant:gateway-cashier', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-07-11 07:33:22.747963+00', '2026-07-15 03:59:23.690915+00', 'perm.merchant:gateway-cashier:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075845892476370944, 'merchant:gateway-cashier:view', 'merchant:gateway-cashier', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-07-11 07:33:22.775546+00', '2026-07-15 03:59:23.690915+00', 'perm.merchant:gateway-cashier:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862264997711873, 'merchant:info:manage', 'merchant:info', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.392603+00', '2026-07-15 03:59:23.691914+00', 'perm.merchant:info:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265001906176, 'merchant:info:view', 'merchant:info', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.393603+00', '2026-07-15 03:59:23.692419+00', 'perm.merchant:info:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000304, 'trade:callback-record:notify', 'trade:callback-record', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-12-05 04:52:49.388368+00', '2026-12-05 04:52:49.388368+00', 'perm.trade:callback-record:notify');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265001906177, 'merchant:store:manage', 'merchant:store', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.393603+00', '2026-07-15 03:59:23.693424+00', 'perm.merchant:store:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265001906178, 'merchant:store:view', 'merchant:store', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.393603+00', '2026-07-15 03:59:23.694425+00', 'perm.merchant:store:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075051483370500096, 'merchant:wx-verify:view', 'merchant:wx-verify', true, '由 @PermCode 扫描同步生成', 1, 1, 2, false, '2026-07-09 02:56:40.884332+00', '2026-07-15 03:59:23.695427+00', 'perm.merchant:wx-verify:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075051483374694400, 'payment:config:wx-verify:manage', 'payment:config:wx-verify', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-09 02:56:40.885336+00', '2026-07-15 03:59:23.696424+00', 'perm.payment:config:wx-verify:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075051483374694401, 'payment:config:wx-verify:view', 'payment:config:wx-verify', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-09 02:56:40.885839+00', '2026-07-15 03:59:23.697425+00', 'perm.payment:config:wx-verify:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2076548115795673088, 'payment:isv:manage', 'payment:isv', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-13 06:03:45.8613+00', '2026-07-15 03:59:23.697931+00', 'perm.payment:isv:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2076548115795673089, 'payment:isv:view', 'payment:isv', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-13 06:03:45.8613+00', '2026-07-15 03:59:23.697931+00', 'perm.payment:isv:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265022877697, 'payment:platform:capability:view', 'payment:platform:capability', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.398114+00', '2026-07-15 03:59:23.698937+00', 'perm.payment:platform:capability:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265027072000, 'payment:platform:pay-channel:view', 'payment:platform:pay-channel', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.399113+00', '2026-07-15 03:59:23.698937+00', 'perm.payment:platform:pay-channel:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265031266304, 'payment:platform:product:view', 'payment:platform:product', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.400113+00', '2026-07-15 03:59:23.699945+00', 'perm.payment:platform:product:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265035460608, 'payment:platform:provider:view', 'payment:platform:provider', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.401117+00', '2026-07-15 03:59:23.700944+00', 'perm.payment:platform:provider:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265039654913, 'system:dict:manage', 'system:dict', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.402115+00', '2026-07-15 03:59:23.702448+00', 'perm.system:dict:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265043849216, 'system:dict:view', 'system:dict', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.403114+00', '2026-07-15 03:59:23.702448+00', 'perm.system:dict:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265043849217, 'system:file:view', 'system:file', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.403114+00', '2026-07-15 03:59:23.703455+00', 'perm.system:file:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265048043520, 'system:log:login:manage', 'system:log:login', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.404113+00', '2026-07-15 03:59:23.703455+00', 'perm.system:log:login:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265048043521, 'system:log:login:view', 'system:log:login', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.404113+00', '2026-07-15 03:59:23.704455+00', 'perm.system:log:login:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265048043522, 'system:log:operate:manage', 'system:log:operate', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.404113+00', '2026-07-15 03:59:23.704455+00', 'perm.system:log:operate:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265052237824, 'system:log:operate:view', 'system:log:operate', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.405113+00', '2026-07-15 03:59:23.706454+00', 'perm.system:log:operate:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741347454976, 'system:notify:notice:manage', 'system:notify:notice', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.41608+00', '2026-07-15 03:59:23.706454+00', 'perm.system:notify:notice:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741381009408, 'system:notify:notice:publish', 'system:notify:notice', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.424595+00', '2026-07-15 03:59:23.707963+00', 'perm.system:notify:notice:publish');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741385203712, 'system:notify:notice:view', 'system:notify:notice', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.425103+00', '2026-07-15 03:59:23.707963+00', 'perm.system:notify:notice:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265056432129, 'system:oss-config:manage', 'system:oss-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.406113+00', '2026-07-15 03:59:23.70998+00', 'perm.system:oss-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265064820736, 'system:oss-config:view', 'system:oss-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.408624+00', '2026-07-15 03:59:23.710979+00', 'perm.system:oss-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265069015040, 'system:platform-config:manage', 'system:platform-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.409623+00', '2026-07-15 03:59:23.710979+00', 'perm.system:platform-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265069015041, 'system:platform-config:view', 'system:platform-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.409623+00', '2026-07-15 03:59:23.71198+00', 'perm.system:platform-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741389398016, 'system:protocol:manage', 'system:protocol', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.42611+00', '2026-07-15 03:59:23.71198+00', 'perm.system:protocol:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741389398017, 'system:protocol:publish', 'system:protocol', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.42611+00', '2026-07-15 03:59:23.71298+00', 'perm.system:protocol:publish');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072232741389398018, 'system:protocol:view', 'system:protocol', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 08:16:00.42611+00', '2026-07-15 03:59:23.713487+00', 'perm.system:protocol:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265073209344, 'system:security-config:manage', 'system:security-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.410622+00', '2026-07-15 03:59:23.713487+00', 'perm.system:security-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2070862265073209345, 'system:security-config:view', 'system:security-config', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-06-27 13:30:13.410622+00', '2026-07-15 03:59:23.713992+00', 'perm.system:security-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072377871723388929, 'trade:fund:manage', 'trade:fund', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 17:52:42.194097+00', '2026-07-15 03:59:23.713992+00', 'perm.trade:fund:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072377871727583232, 'trade:fund:view', 'trade:fund', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 17:52:42.195094+00', '2026-07-15 03:59:23.715001+00', 'perm.trade:fund:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075769305903063040, 'trade:gateway-order:manage', 'trade:gateway-order', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-11 02:29:03.113055+00', '2026-07-15 03:59:23.715001+00', 'perm.trade:gateway-order:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2075769305903063041, 'trade:gateway-order:view', 'trade:gateway-order', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-11 02:29:03.113565+00', '2026-07-15 03:59:23.715001+00', 'perm.trade:gateway-order:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072377871668862976, 'trade:order:manage', 'trade:order', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 17:52:42.183588+00', '2026-07-15 03:59:23.715999+00', 'perm.trade:order:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072377871723388928, 'trade:order:view', 'trade:order', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-01 17:52:42.194097+00', '2026-07-15 03:59:23.715999+00', 'perm.trade:order:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072990657130180608, 'trade:refund:manage', 'trade:refund', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-03 10:27:41.620782+00', '2026-07-15 03:59:23.715999+00', 'perm.trade:refund:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2072990657130180609, 'trade:refund:view', 'trade:refund', true, '由 @PermCode 扫描同步生成', 1, 1, 1, false, '2026-07-03 10:27:41.620782+00', '2026-07-15 03:59:23.717505+00', 'perm.trade:refund:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866295577419776, 'trade:callback-record:view', 'trade:callback-record', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-22 09:49:01.56951+00', '2026-07-22 09:49:01.575017+00', 'perm.trade:callback-record:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866295615168512, 'trade:mch-notice:manage', 'trade:mch-notice', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-22 09:49:01.578524+00', '2026-07-22 09:49:01.578524+00', 'perm.trade:mch-notice:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866295619362816, 'trade:mch-notice:view', 'trade:mch-notice', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-07-22 09:49:01.579524+00', '2026-07-22 09:49:01.579524+00', 'perm.trade:mch-notice:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082811057154473984, 'merchant:gateway-pay-config:manage', 'merchant:gateway-pay-config', true, NULL, 1, 1, 0, false, '2026-07-30 12:50:27.440009+00', '2026-07-30 12:50:27.44601+00', 'perm.merchant:gateway-pay-config:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2082811057204805632, 'merchant:gateway-pay-config:view', 'merchant:gateway-pay-config', true, NULL, 1, 1, 0, false, '2026-07-30 12:50:27.452008+00', '2026-07-30 12:50:27.452008+00', 'perm.merchant:gateway-pay-config:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2100000000000000001, 'iam:login-security:view', 'iam:login-security', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-12-05 09:09:35.517799+00', '2026-12-05 09:09:35.517799+00', 'perm.iam:login-security:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2089898876302675968, 'trade:alloc:view', 'trade:alloc', true, NULL, 1, 1, 0, false, '2026-08-19 02:14:55.211906+00', '2026-08-19 02:14:55.211906+00', 'perm.trade:alloc:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000301, 'trade:abnormal-order:view', 'trade:abnormal-order', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-29 16:00:00+00', '2026-08-29 16:00:00+00', 'perm.trade:abnormal-order:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000302, 'trade:abnormal-order:manage', 'trade:abnormal-order', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-29 16:00:00+00', '2026-08-29 16:00:00+00', 'perm.trade:abnormal-order:manage');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000303, 'trade:fund-flow:view', 'trade:fund-flow', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-08-29 16:00:00+00', '2026-08-29 16:00:00+00', 'perm.trade:fund-flow:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2079866296000000570, 'trade:unipay-log:view', 'trade:unipay-log', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-10-10 00:00:00+00', '2026-10-10 00:00:00+00', 'perm.trade:unipay-log:view');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2118263341166288896, 'device:qrcode:export', 'device:qrcode', true, NULL, 1, 1, 0, false, '2026-11-05 08:45:10.620868+00', '2026-11-05 08:45:10.620868+00', 'perm.device:qrcode:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2118263341183066112, 'device:virtual:export', 'device:virtual', true, NULL, 1, 1, 0, false, '2026-11-05 08:45:10.624873+00', '2026-11-05 08:45:10.624873+00', 'perm.device:virtual:export');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2100000000000000002, 'iam:login-security:kickout', 'iam:login-security', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-12-05 09:09:35.517799+00', '2026-12-05 09:09:35.517799+00', 'perm.iam:login-security:kickout');
INSERT INTO public.iam_perm_code (id, code, menu_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2100000000000000003, 'iam:login-security:unlock', 'iam:login-security', true, '由 @PermCode 扫描同步生成', 1, 1, 0, false, '2026-12-05 09:09:35.517799+00', '2026-12-05 09:09:35.517799+00', 'perm.iam:login-security:unlock');

--
-- Data for Name: iam_role; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_role (id, code, client_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (1, 'admin_admin', 'admin', true, '系统内置运营管理员角色', 1, 1, 0, false, '2026-07-14 07:08:13.608733+00', '2026-07-14 07:08:13.608733+00', 'role.admin_admin');
INSERT INTO public.iam_role (id, code, client_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (2, 'merchant_admin', 'merchant', true, '系统内置商户管理员角色', 1, 1, 0, false, '2026-07-14 07:08:13.608733+00', '2026-07-14 07:08:13.608733+00', 'role.merchant_admin');
INSERT INTO public.iam_role (id, code, client_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (3, 'merchant_user', 'merchant', true, '系统内置商户普通用户角色', 1, 1, 0, false, '2026-10-09 00:00:00+00', '2026-10-09 00:00:00+00', 'role.merchant_user');
INSERT INTO public.iam_role (id, code, client_code, internal, remark, creator, last_modifier, version, deleted, create_time, last_modified_time, i18n_key) VALUES (6, 'merchant_cashier', 'merchant', true, '系统内置商户收银员角色', 1, 1, 0, false, '2026-11-18 08:00:34.992618+00', '2026-11-18 08:00:34.992618+00', 'role.merchant_cashier');

--
-- Data for Name: iam_role_code; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264909631489, 1, 2070862264909631489);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264913825792, 1, 2070862264913825792);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2076550114998755328, 1, 2076548114998755328);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264922214401, 1, 2070862264922214401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264930603008, 1, 2070862264930603008);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264934797312, 1, 2070862264934797312);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2076550115791478784, 1, 2076548115791478784);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2076550115795673088, 1, 2076548115795673088);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2076550115795673089, 1, 2076548115795673089);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264985128961, 1, 2070862264985128961);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264993517568, 1, 2070862264993517568);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264993517569, 1, 2070862264993517569);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264997711872, 1, 2070862264997711872);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264968351744, 1, 2070862264968351744);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264968351745, 1, 2070862264968351745);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264989323264, 1, 2070862264989323264);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264989323265, 1, 2070862264989323265);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264997711873, 1, 2070862264997711873);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265001906176, 1, 2070862265001906176);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265001906177, 1, 2070862265001906177);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265001906178, 1, 2070862265001906178);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264976740353, 1, 2070862264976740353);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264980934657, 1, 2070862264980934657);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264985128960, 1, 2070862264985128960);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264980934656, 1, 2070862264980934656);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864264976740352, 1, 2070862264976740352);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265022877697, 1, 2070862265022877697);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265031266304, 1, 2070862265031266304);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265035460608, 1, 2070862265035460608);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265039654913, 1, 2070862265039654913);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265043849216, 1, 2070862265043849216);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265048043520, 1, 2070862265048043520);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265048043521, 1, 2070862265048043521);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265048043522, 1, 2070862265048043522);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265052237824, 1, 2070862265052237824);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741347454976, 1, 2072232741347454976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741381009408, 1, 2072232741381009408);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741385203712, 1, 2072232741385203712);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741389398016, 1, 2072232741389398016);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741389398017, 1, 2072232741389398017);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072234741389398018, 1, 2072232741389398018);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265069015040, 1, 2070862265069015040);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265056432129, 1, 2070862265056432129);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265018683392, 1, 2070862265018683392);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265022877696, 1, 2070862265022877696);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265027072000, 1, 2070862265027072000);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265073209344, 1, 2070862265073209344);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072992657130180608, 1, 2072990657130180608);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072992657130180609, 1, 2072990657130180609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072379871723388929, 1, 2072377871723388929);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072379871727583232, 1, 2072377871727583232);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265043849217, 1, 2070862265043849217);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265064820736, 1, 2070862265064820736);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072379871668862976, 1, 2072377871668862976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2072379871723388928, 1, 2072377871723388928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075053483223699456, 1, 2075051483223699456);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075053483370500096, 1, 2075051483370500096);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075454237802512384, 1, 2075452237802512384);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075454238549098496, 1, 2075452238549098496);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075454238553292800, 1, 2075452238553292800);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075053483374694400, 1, 2075051483374694400);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075053483374694401, 1, 2075051483374694401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075454238557487104, 1, 2075452238557487104);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075454238561681408, 1, 2075452238561681408);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075771305903063040, 1, 2075769305903063040);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075771305903063041, 1, 2075769305903063041);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075847892346347520, 1, 2075845892346347520);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2075847892476370944, 1, 2075845892476370944);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265073209345, 1, 2070862265073209345);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2070864265069015041, 1, 2070862265069015041);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149952053248, 2, 2079866295619362816);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149964636160, 2, 2079866295615168512);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149964636161, 2, 2079866295577419776);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149968830464, 2, 2072377871727583232);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149968830465, 2, 2072377871723388929);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149968830466, 2, 2072990657130180609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149968830467, 2, 2072990657130180608);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149973024771, 2, 2070862265001906178);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149973024772, 2, 2070862265001906177);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219072, 2, 2078486217954107392);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219073, 2, 2078486217727614976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219074, 2, 2070862264993517568);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219075, 2, 2070862264985128961);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219076, 2, 2070862264913825792);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219077, 2, 2070862264909631489);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149977219078, 2, 2080304418371350528);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149981413376, 2, 2080304418086137856);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149981413377, 2, 2070862264989323265);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149981413378, 2, 2070862264989323264);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149981413383, 2, 2075845892476370944);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149985607680, 2, 2075845892346347520);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149985607683, 2, 2077241592707678208);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080584149989801984, 2, 2077241592518934528);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080641499132018688, 2, 2070862264997711872);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080641499140407296, 2, 2070862264993517569);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080662590080622592, 2, 2075051483370500096);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080662590093205504, 2, 2075051483223699456);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080835059898798080, 2, 2076548115791478784);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080835059907186688, 2, 2076548114998755328);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080921659357941760, 2, 2070862264934797312);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080921659366330368, 2, 2070862264930603008);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080921659366330369, 2, 2078479091642855424);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080921659366330370, 2, 2070862264922214401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2080921659366330371, 2, 2075452237802512384);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959894851584, 2, 2082811057204805632);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434496, 2, 2082811057154473984);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434497, 2, 2082124981007970304);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434498, 2, 2082124980798255104);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434499, 2, 2072377871723388928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434500, 2, 2072377871668862976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959907434501, 2, 2075769305903063041);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959911628800, 2, 2075769305903063040);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959911628801, 2, 2082124981012164610);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959911628802, 2, 2082124981012164609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959911628803, 2, 2082124981016358913);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083360959915823104, 2, 2082124981016358912);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2077568468000000101, 1, 2077568468000000001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2077568468000000102, 1, 2077568468000000002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051076382720, 2, 2092881952648650755);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051088965632, 2, 2092881952648650754);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051088965633, 2, 2092881952648650753);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159936, 2, 2092881952648650752);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159937, 2, 2092881952623484928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159938, 2, 2089898876302675968);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159939, 2, 2089898876290093056);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159940, 2, 2083000000000000002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093159941, 2, 2083000000000000001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092899374299574272, 2, 2070862265001906176);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092899374316351488, 2, 2070862264997711873);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092949683558379521, 2, 2080921585609494528);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092949683558379522, 2, 2080921585542385664);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000321, 2, 2075452238553292800);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000322, 2, 2075452238549098496);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000311, 2, 2079866296000000301);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000312, 2, 2079866296000000303);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098298729876623360, 2, 2079866296000000302);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521682194432, 1, 2079866296000000004);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521694777344, 1, 2077568467225194496);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521694777345, 1, 2077568467221000193);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521694777346, 1, 2077568467221000192);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521698971648, 1, 2079866296000000003);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521698971649, 1, 2079866296000000002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521698971650, 1, 2079866296000000001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521698971653, 1, 2098261722194448384);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521703165952, 1, 2078479091688992768);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521703165953, 1, 2078479091684798466);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521703165954, 1, 2080304418371350528);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521703165955, 1, 2080304418086137856);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521703165956, 1, 2080304418371350530);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360256, 1, 2080304418371350529);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360257, 1, 2082124981007970304);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360258, 1, 2082124980798255104);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360259, 1, 2082124981012164608);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360260, 1, 2082124981007970305);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521707360261, 1, 2082636699480023040);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521711554560, 1, 2082636699320639488);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521711554561, 1, 2077568467208417280);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521711554562, 1, 2077568466990313472);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521711554563, 1, 2077568467216805888);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521711554564, 1, 2082811057204805632);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521715748864, 1, 2082811057154473984);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521715748865, 1, 2077241592707678208);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521715748866, 1, 2077241592518934528);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521715748867, 1, 2092881952648650755);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521715748868, 1, 2092881952648650754);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521719943168, 1, 2092881952648650753);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521719943169, 1, 2092881952648650752);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521719943170, 1, 2092881952623484928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521719943171, 1, 2078486217954107392);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521719943172, 1, 2078486217727614976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521724137472, 1, 2089898876302675968);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521724137473, 1, 2089898876290093056);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521724137474, 1, 2079866296000000303);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521724137475, 1, 2079866296000000302);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521724137476, 1, 2079866296000000301);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521728331776, 1, 2083000000000000002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521732526080, 1, 2083000000000000001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521732526081, 1, 2079866295619362816);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521732526082, 1, 2079866295615168512);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521732526083, 1, 2079866295577419776);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521732526084, 1, 2078479091642855424);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521736720384, 1, 2082124981012164610);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521736720385, 1, 2082124981012164609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521736720386, 1, 2082124981016358913);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521736720387, 1, 2082124981016358912);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083100000000000001, 1, 2083000000000000003);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083100000000000002, 1, 2083000000000000004);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083100000000000003, 1, 2083000000000000005);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083100000000000004, 1, 2083000000000000006);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083100000000000005, 1, 2083000000000000007);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083200000000000001, 2, 2083000000000000003);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083200000000000002, 2, 2083000000000000004);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083200000000000003, 2, 2083000000000000005);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083200000000000004, 2, 2083000000000000006);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2083200000000000005, 2, 2083000000000000007);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521800000557, 1, 2079866296000000557);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521800000558, 1, 2079866296000000558);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521800000559, 1, 2079866296000000559);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2092882051093160000, 2, 2079866296000000710);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003001, 1, 2079866296000002001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003002, 1, 2079866296000002002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342596546560, 1, 2118263341183066112);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740864, 1, 2118263341166288896);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003003, 2, 2079866296000002001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003004, 2, 2079866296000002002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740865, 2, 2079866296000000570);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740866, 2, 2118263341166288896);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740867, 2, 2118263341183066112);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740869, 3, 2079866296000000301);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740870, 3, 2089898876302675968);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740871, 3, 2079866295577419776);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740872, 3, 2079866296000000303);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740873, 3, 2072377871727583232);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740874, 3, 2075769305903063041);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740875, 3, 2079866295619362816);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740876, 3, 2072377871723388928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740877, 3, 2072990657130180609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2118263342600740878, 3, 2079866296000000570);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003010, 2, 2079866296000002010);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000003011, 2, 2079866296000002011);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521800000601, 1, 2079866296000000601);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2098335521800000602, 1, 2079866296000000602);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2084000000000000014, 6, 2072990657130180608);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2084000000000000013, 6, 2072990657130180609);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2084000000000000012, 6, 2072377871668862976);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2084000000000000011, 6, 2072377871723388928);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000411, 1, 2079866296000000401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000412, 1, 2079866296000000402);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000413, 2, 2079866296000000401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000414, 2, 2079866296000000402);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000415, 3, 2079866296000000401);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000416, 3, 2079866296000000402);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2079866296000000313, 2, 2079866296000000304);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2100000000000000011, 1, 2100000000000000001);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2100000000000000012, 1, 2100000000000000002);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2100000000000000013, 1, 2100000000000000003);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2096121916372000101, 1, 2096121916372000100);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2096121916372000102, 2, 2096121916372000100);
INSERT INTO public.iam_role_code (id, role_id, code_id) VALUES (2096121917350000102, 1, 2096121917350000100);

--
-- Data for Name: iam_user_expand_info; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_user_expand_info (id, sex, avatar, birthday, last_login_ip, login_count, register_source, register_channel, creator, last_modifier, version, deleted, create_time, last_modified_time, last_login_time, register_time, current_login_time) VALUES (1, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 180, NULL, NULL, 0, 1, 12, false, '2026-03-28 14:26:08+00', '2026-07-16 05:09:46.145161+00', '2026-12-01 14:43:09.445399+00', NULL, '2026-12-01 14:43:09.445399+00');

--
-- Data for Name: iam_user_info; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_user_info (id, name, client_code, account, password, phone, email, administrator, status, creator, last_modifier, version, deleted, create_time, last_modified_time) VALUES (1, '超级管理员', 'admin', 'bootx', '$2a$10$HiIvaX7tbGWDeRVSciX/LuIAIYUgVJwasWtstsXsakpt0d9Sw.cKG', NULL, NULL, true, 'normal', 0, 1, 18, false, '2026-03-28 14:26:08+00', '2026-10-09 08:22:54.086025+00');

--
-- Data for Name: iam_user_password_security; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_user_password_security (id, password_error_count, lock_time, password_expire_time, last_change_password_time, initial_password, creator, create_time, last_modifier, last_modified_time, version, deleted, last_failure_time) VALUES (1, 0, NULL, '2026-11-25 05:33:25.810572+00', '2026-08-27 05:33:25.821574+00', false, 0, '2026-03-28 22:26:08+00', 0, '2026-03-28 22:26:00+00', 0, false, NULL);

--
-- Data for Name: iam_user_role; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.iam_user_role (id, user_id, role_id) VALUES (1, 1, 1);

--
-- Data for Name: pay_md_capability; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5001, 'aggregate_pay_qrcode', 0, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5003, 'wechat_cashier', 2, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5004, 'wechat_jsapi', 3, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5005, 'wechat_app', 4, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5006, 'wechat_h5', 5, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5007, 'wechat_qr', 6, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5008, 'wechat_mini', 7, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5009, 'wechat_barcode', 8, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5010, 'alipay_barcode', 9, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5012, 'alipay_app', 11, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5013, 'alipay_h5', 12, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5014, 'alipay_pc', 13, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5015, 'alipay_jsapi', 14, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5020, 'visa_card_gateway', 19, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5021, 'visa_card_present', 20, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5022, 'mastercard_card_gateway', 21, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5023, 'mastercard_card_present', 22, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (7001, 'douyin_qr', 1, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (7002, 'douyin_jsapi', 2, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (7003, 'douyin_h5', 3, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (7004, 'douyin_app', 4, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5011, 'alipay_qr', 10, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5016, 'union_qr', 15, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5019, 'union_jsapi', 18, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5018, 'union_h5', 17, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (5017, 'union_barcode', 16, NULL, false, 1, '2026-05-29 04:18:20.415995+00', 0, 1, '2026-05-29 04:18:20.415995+00');
INSERT INTO public.pay_md_capability (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (7005, 'ecny_qr', 1, NULL, false, NULL, NULL, 0, NULL, '2026-10-16 00:00:00+00');

--
-- Data for Name: pay_md_channel; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (1, 'alipay', 1, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (3, 'wechat', 2, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (13, 'hkrt_pay', 9, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (14, 'fuyou_pay', 13, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (15, 'sheng_pay', 14, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (16, 'ysep_pay', 15, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (18, 'sand_pay', 12, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (19, 'yee_pay', 10, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (20, 'jee_pay', 17, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (9, 'douyin', 3, 'douyinPay', 1, '2026-06-15 00:00:00+00', 1, '2026-06-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (11, 'huifu', 11, 'huifu', 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (91001, 'union_pay', 4, NULL, 1, '2026-08-02 08:38:10.079913+00', 1, '2026-08-02 08:38:10.079913+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (5, 'ums_pay', 5, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (8, 'lakala_pay', 6, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (6, 'leshua_pay', 7, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (7, 'vbill_pay', 8, NULL, 1, '2026-05-29 00:00:00+00', 1, '2026-05-29 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (21, 'easy_pay', 19, NULL, 1, '2026-09-18 00:00:00+00', 1, '2026-09-18 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (22, 'xingyi_pay', 20, NULL, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (23, 'long_pay', 21, NULL, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (24, 'allin_pay', 22, NULL, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (25, 'shouqianba', 23, NULL, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (26, 'llianpay', 24, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (29, 'jlpay', 27, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (30, 'helipay', 28, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (31, 'fubei', 29, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (32, 'epaylinks', 30, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (66, 'umfpay', 61, NULL, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (67, 'yisheng_pay', 62, NULL, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (92001, 'stripe', 63, 'stripe', 1, '2026-08-02 13:04:19.050804+00', 1, '2026-08-02 13:04:19.050804+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (33, 'paypal', 64, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (34, 'airwallex', 65, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (35, 'cpcn', 33, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (36, 'baofu', 34, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (38, 'yizhifubj', 36, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (61, 'payssion', 66, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (40, 'duolabao', 38, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (92002, 'worldfirst', 67, NULL, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (92003, 'lianlian_global', 68, NULL, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (92004, 'pingpong', 69, NULL, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (45, 'youzan', 43, NULL, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false);
INSERT INTO public.pay_md_channel (id, code, sort_no, icon, creator, create_time, last_modifier, last_modified_time, version, deleted) VALUES (17, 'kuaiqian_pay', 16, NULL, 1, '2026-07-05 23:19:01.965299+00', 1, '2026-07-05 23:19:01.965299+00', 0, false);

--
-- Data for Name: pay_md_method; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003001, 'aggregate_pay_qrcode', 1, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003003, 'wechat_cashier', 3, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003004, 'wechat_qr', 4, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003005, 'wechat_jsapi', 5, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003006, 'wechat_mini', 6, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003007, 'wechat_h5', 7, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003008, 'wechat_app', 8, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003009, 'wechat_barcode', 9, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003010, 'alipay_qr', 10, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003012, 'alipay_jsapi', 12, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003014, 'alipay_pc', 14, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003015, 'alipay_h5', 15, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003016, 'alipay_app', 16, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003017, 'alipay_barcode', 17, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003018, 'union_qr', 18, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003019, 'union_jsapi', 19, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003020, 'union_h5', 20, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003022, 'visa_card_gateway', 22, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003023, 'visa_card_present', 23, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003024, 'mastercard_card_gateway', 24, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003025, 'mastercard_card_present', 25, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003026, 'other', 26, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003027, 'douyin_qr', 1, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003028, 'douyin_jsapi', 2, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003029, 'douyin_h5', 3, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003030, 'douyin_app', 4, NULL, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003021, 'union_barcode', 21, NULL, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00');
INSERT INTO public.pay_md_method (id, code, sort_no, description, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (502003031, 'ecny_qr', 1, NULL, false, NULL, NULL, 0, NULL, '2026-10-16 00:00:00+00');

--
-- Data for Name: pay_md_product; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (1001, 'alipay_isv', 'alipay', 11, NULL, NULL, NULL, NULL, 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10009, 'wechat_pay', 'wechat', 20, NULL, NULL, NULL, NULL, 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (1003, 'wechat_isv', 'wechat', 21, NULL, NULL, NULL, NULL, 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (96001, 'union_pay', 'union_pay', 40, 1, '2026-08-02 09:33:13.989427+00', 1, '2026-08-02 09:33:13.989427+00', 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10001, 'ums_qrcode', 'ums_pay', 50, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10002, 'ums_jsapi', 'ums_pay', 51, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10003, 'ums_app', 'ums_pay', 52, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10004, 'ums_mini', 'ums_pay', 53, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10005, 'ums_h5', 'ums_pay', 54, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10006, 'ums_barcode', 'ums_pay', 55, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10010, 'douyin_pay', 'douyin', 30, NULL, NULL, NULL, NULL, 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10022, 'leshua_pay', 'leshua_pay', 70, 1, '2026-07-06 00:00:00+00', 1, '2026-07-06 00:00:00+00', 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10023, 'vbill_pay', 'vbill_pay', 80, 1, '2026-07-06 00:00:00+00', 1, '2026-07-06 00:00:00+00', 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10024, 'hm_pay', 'sand_pay', 90, 1, '2026-07-07 00:00:00+00', 1, '2026-07-07 14:08:28.223227+00', 1, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10008, 'alipay', 'alipay', 10, NULL, NULL, 1, '2026-09-13 03:36:30.587838+00', 6, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (92001, 'stripe_pay', 'stripe', 420, 1, '2026-08-02 13:04:19.05231+00', 1, '2026-08-02 13:04:19.05231+00', 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10007, 'lakala_pay', 'lakala_pay', 60, NULL, NULL, NULL, NULL, 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10012, 'ada_pay', 'huifu', 101, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, true, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10018, 'kuaiqian_pay', 'kuaiqian_pay', 280, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10036, 'fuyou_internet', 'fuyou_pay', 132, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10013, 'dougong_pay', 'huifu', 100, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-26 12:07:40.114398+00', 4, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10014, 'hkrt_pay', 'hkrt_pay', 110, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10020, 'yee_pay', 'yee_pay', 120, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10015, 'fuyou_pay', 'fuyou_pay', 130, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10016, 'sheng_pay', 'sheng_pay', 170, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-09-17 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10031, 'allin_cloud', 'allin_pay', 370, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, true, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10032, 'allin_cashier', 'allin_pay', 371, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, true, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10026, 'easy_pay', 'easy_pay', 330, 1, '2026-09-18 00:00:00+00', 1, '2026-09-19 03:18:26.704188+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10035, 'fuyou_direct', 'fuyou_pay', 131, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10025, 'sheng_isv', 'sheng_pay', 171, 1, '2026-09-17 00:00:00+00', 1, '2026-09-18 10:02:53.59328+00', 1, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10033, 'allin_payfund', 'allin_pay', 372, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, true, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10034, 'allin_direct', 'allin_pay', 373, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, true, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10037, 'fuyou_h5', 'fuyou_pay', 133, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10030, 'shouqianba', 'shouqianba', 380, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 03:18:02.686831+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10038, 'sand_pay', 'sand_pay', 91, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10027, 'xingyi_pay', 'xingyi_pay', 350, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10017, 'ysep_pay', 'ysep_pay', 141, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10021, 'jee_pay', 'jee_pay', 290, 1, '2026-07-05 23:19:01.974607+00', 1, '2026-07-05 23:19:01.974607+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10028, 'long_pay', 'long_pay', 360, 1, '2026-09-19 00:00:00+00', 1, '2026-09-19 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10078, 'payssion', 'payssion', 410, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10048, 'paypal', 'paypal', 390, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10049, 'airwallex', 'airwallex', 400, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10040, 'huifu_ecny', 'huifu', 102, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10082, 'lakala_moss', 'lakala_pay', 61, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10083, 'fuyou_partner', 'fuyou_pay', 134, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10039, 'yseqt_pay', 'ysep_pay', 140, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10041, 'llian_pay', 'llianpay', 150, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10046, 'fubei_pay', 'fubei', 190, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10045, 'heli_pay', 'helipay', 180, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10044, 'jl_pay', 'jlpay', 160, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10047, 'epay_links', 'epaylinks', 200, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10050, 'cpcn_pay', 'cpcn', 230, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10051, 'baofu_pay', 'baofu', 240, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10062, 'youzan_pay', 'youzan', 270, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10054, 'yizhifubj_pay', 'yizhifubj', 250, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10057, 'duolabao_pay', 'duolabao', 260, 1, '2026-10-15 00:00:00+00', 1, '2026-10-15 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (96002, 'worldfirst', 'worldfirst', 430, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (96003, 'lianlian_global', 'lianlian_global', 440, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (96004, 'pingpong', 'pingpong', 450, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, false);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10087, 'umf_pay', 'umfpay', 320, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, true);
INSERT INTO public.pay_md_product (id, code, channel, sort_no, creator, create_time, last_modifier, last_modified_time, version, deleted, sandbox, enabled) VALUES (10088, 'yisheng_pay', 'yisheng_pay', 340, 1, '2026-10-16 00:00:00+00', 1, '2026-10-16 00:00:00+00', 0, false, false, true);

--
-- Data for Name: pay_md_product_capability; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6001, 'alipay_isv', 'alipay_barcode', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (92001, 'stripe_pay', 'visa_card_gateway', 1, false, 1, '2026-08-02 13:04:19.055745+00', 0, 1, '2026-08-02 13:04:19.055745+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6003, 'alipay_isv', 'alipay_jsapi', 2, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6004, 'alipay_isv', 'alipay_pc', 3, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6005, 'alipay_isv', 'alipay_h5', 4, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6006, 'alipay_isv', 'alipay_app', 5, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6010, 'wechat_isv', 'wechat_qr', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6011, 'wechat_isv', 'wechat_app', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6012, 'wechat_isv', 'wechat_h5', 2, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6013, 'wechat_isv', 'wechat_barcode', 3, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6014, 'wechat_isv', 'wechat_jsapi', 4, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6015, 'wechat_isv', 'wechat_mini', 5, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6020, 'ums_qrcode', 'aggregate_pay_qrcode', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (92002, 'stripe_pay', 'mastercard_card_gateway', 2, false, 1, '2026-08-02 13:04:19.057452+00', 0, 1, '2026-08-02 13:04:19.057452+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6023, 'ums_qrcode', 'wechat_qr', 3, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6030, 'ums_jsapi', 'wechat_jsapi', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6031, 'ums_jsapi', 'alipay_jsapi', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6040, 'ums_app', 'wechat_app', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6041, 'ums_app', 'alipay_app', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6050, 'ums_mini', 'wechat_mini', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6060, 'ums_h5', 'wechat_h5', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6061, 'ums_h5', 'alipay_h5', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6080, 'lakala_pay', 'wechat_barcode', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6081, 'lakala_pay', 'alipay_barcode', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6083, 'lakala_pay', 'wechat_jsapi', 3, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6084, 'lakala_pay', 'wechat_app', 4, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6085, 'lakala_pay', 'wechat_mini', 5, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6087, 'lakala_pay', 'alipay_jsapi', 7, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20081, 'alipay', 'alipay_barcode', 1, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20083, 'alipay', 'alipay_jsapi', 3, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20085, 'alipay', 'alipay_pc', 5, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20086, 'alipay', 'alipay_h5', 6, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20087, 'alipay', 'alipay_app', 7, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20091, 'wechat_pay', 'wechat_qr', 1, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20092, 'wechat_pay', 'wechat_app', 2, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20093, 'wechat_pay', 'wechat_h5', 3, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20094, 'wechat_pay', 'wechat_barcode', 4, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20095, 'wechat_pay', 'wechat_jsapi', 5, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20096, 'wechat_pay', 'wechat_mini', 6, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20101, 'douyin_pay', 'douyin_qr', 1, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20102, 'douyin_pay', 'douyin_jsapi', 2, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20103, 'douyin_pay', 'douyin_h5', 3, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20104, 'douyin_pay', 'douyin_app', 4, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21017, 'ada_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21018, 'ada_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21019, 'ada_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21020, 'ada_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21021, 'ada_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21022, 'ada_pay', 'wechat_barcode', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6002, 'alipay_isv', 'alipay_qr', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6022, 'ums_qrcode', 'alipay_qr', 2, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6086, 'lakala_pay', 'alipay_qr', 6, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (20082, 'alipay', 'alipay_qr', 2, false, NULL, NULL, 0, NULL, NULL);
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6021, 'ums_qrcode', 'union_qr', 1, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6088, 'lakala_pay', 'union_qr', 8, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6089, 'lakala_pay', 'union_jsapi', 9, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6062, 'ums_h5', 'union_h5', 2, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6070, 'ums_barcode', 'union_barcode', 0, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6082, 'lakala_pay', 'union_barcode', 2, false, 1, '2026-05-29 07:03:18.274881+00', 0, 1, '2026-05-29 07:03:18.274881+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21024, 'ada_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21025, 'ada_pay', 'alipay_app', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21026, 'ada_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21027, 'ada_pay', 'alipay_pc', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21028, 'ada_pay', 'alipay_barcode', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21033, 'dougong_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21034, 'dougong_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21035, 'dougong_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21036, 'dougong_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21037, 'dougong_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21038, 'dougong_pay', 'wechat_barcode', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21040, 'dougong_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21041, 'dougong_pay', 'alipay_app', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21042, 'dougong_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21043, 'dougong_pay', 'alipay_pc', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21044, 'dougong_pay', 'alipay_barcode', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21049, 'hkrt_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21050, 'hkrt_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21051, 'hkrt_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21052, 'hkrt_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21053, 'hkrt_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21054, 'hkrt_pay', 'wechat_barcode', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21056, 'hkrt_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21057, 'hkrt_pay', 'alipay_app', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21058, 'hkrt_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21059, 'hkrt_pay', 'alipay_pc', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21060, 'hkrt_pay', 'alipay_barcode', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21065, 'fuyou_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21066, 'fuyou_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21067, 'fuyou_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21068, 'fuyou_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21069, 'fuyou_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21070, 'fuyou_pay', 'wechat_barcode', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21072, 'fuyou_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21073, 'fuyou_pay', 'alipay_app', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21074, 'fuyou_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21075, 'fuyou_pay', 'alipay_pc', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21076, 'fuyou_pay', 'alipay_barcode', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21081, 'sheng_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21082, 'sheng_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21083, 'sheng_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21084, 'sheng_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21085, 'sheng_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21086, 'sheng_pay', 'wechat_barcode', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21088, 'sheng_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21089, 'sheng_pay', 'alipay_app', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21090, 'sheng_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21091, 'sheng_pay', 'alipay_pc', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21029, 'ada_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21045, 'dougong_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21061, 'hkrt_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21077, 'fuyou_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21030, 'ada_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21046, 'dougong_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21062, 'hkrt_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21078, 'fuyou_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21031, 'ada_pay', 'union_h5', 14, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21047, 'dougong_pay', 'union_h5', 14, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21063, 'hkrt_pay', 'union_h5', 14, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21079, 'fuyou_pay', 'union_h5', 14, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21032, 'ada_pay', 'union_barcode', 15, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21048, 'dougong_pay', 'union_barcode', 15, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21064, 'hkrt_pay', 'union_barcode', 15, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21080, 'fuyou_pay', 'union_barcode', 15, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21092, 'sheng_pay', 'alipay_barcode', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21097, 'ysep_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21098, 'ysep_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21501, 'long_pay', 'aggregate_pay_qrcode', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21101, 'ysep_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21104, 'ysep_pay', 'alipay_jsapi', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21106, 'ysep_pay', 'alipay_h5', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21502, 'llian_pay', 'wechat_mini', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21093, 'sheng_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21109, 'ysep_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21094, 'sheng_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21110, 'ysep_pay', 'union_jsapi', 13, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21095, 'sheng_pay', 'union_h5', 14, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21096, 'sheng_pay', 'union_barcode', 15, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21161, 'jee_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21162, 'jee_pay', 'wechat_jsapi', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21163, 'jee_pay', 'wechat_app', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21164, 'jee_pay', 'wechat_h5', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21165, 'jee_pay', 'wechat_mini', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21167, 'jee_pay', 'alipay_jsapi', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21168, 'jee_pay', 'alipay_app', 7, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21169, 'jee_pay', 'alipay_h5', 8, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21170, 'jee_pay', 'alipay_pc', 9, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21023, 'ada_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21039, 'dougong_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21055, 'hkrt_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21071, 'fuyou_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21087, 'sheng_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21103, 'ysep_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21166, 'jee_pay', 'alipay_qr', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6100, 'leshua_pay', 'wechat_barcode', 0, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6101, 'leshua_pay', 'alipay_barcode', 1, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6103, 'leshua_pay', 'wechat_jsapi', 3, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6104, 'leshua_pay', 'wechat_mini', 4, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6105, 'leshua_pay', 'alipay_qr', 5, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6106, 'leshua_pay', 'alipay_jsapi', 6, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6200, 'hm_pay', 'aggregate_pay_qrcode', 0, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6202, 'hm_pay', 'wechat_qr', 2, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6203, 'hm_pay', 'wechat_jsapi', 3, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6204, 'hm_pay', 'wechat_mini', 4, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6205, 'hm_pay', 'alipay_qr', 5, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6206, 'hm_pay', 'alipay_jsapi', 6, false, 1, '2026-07-07 00:00:00+00', 0, 1, '2026-07-07 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6300, 'vbill_pay', 'wechat_jsapi', 0, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6301, 'vbill_pay', 'wechat_mini', 1, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6302, 'vbill_pay', 'wechat_qr', 2, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6303, 'vbill_pay', 'wechat_barcode', 3, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6304, 'vbill_pay', 'wechat_cashier', 4, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6305, 'vbill_pay', 'alipay_jsapi', 5, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6307, 'vbill_pay', 'alipay_qr', 7, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6308, 'vbill_pay', 'alipay_barcode', 8, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (97001, 'union_pay', 'union_qr', 1, false, 1, '2026-08-02 09:33:13.993374+00', 0, 1, '2026-08-02 09:33:13.993374+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21145, 'yee_pay', 'wechat_qr', 1, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21151, 'yee_pay', 'alipay_qr', 2, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21157, 'yee_pay', 'union_qr', 3, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21148, 'yee_pay', 'wechat_h5', 4, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21154, 'yee_pay', 'alipay_h5', 5, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21125, 'kuaiqian_pay', 'union_qr', 12, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21119, 'kuaiqian_pay', 'alipay_qr', 6, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (97002, 'union_pay', 'union_h5', 2, false, 1, '2026-08-02 09:33:13.993374+00', 0, 1, '2026-08-02 09:33:13.993374+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (97003, 'union_pay', 'union_barcode', 3, false, 1, '2026-08-02 09:33:13.993374+00', 0, 1, '2026-08-02 09:33:13.993374+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21171, 'jee_pay', 'union_qr', 10, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6108, 'leshua_pay', 'union_qr', 8, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6310, 'vbill_pay', 'union_qr', 10, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21172, 'jee_pay', 'union_jsapi', 11, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6109, 'leshua_pay', 'union_jsapi', 9, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6309, 'vbill_pay', 'union_jsapi', 9, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6102, 'leshua_pay', 'union_barcode', 2, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (6311, 'vbill_pay', 'union_barcode', 11, false, 1, '2026-07-06 00:00:00+00', 0, 1, '2026-07-06 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21173, 'sheng_isv', 'wechat_qr', 0, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21174, 'sheng_isv', 'wechat_jsapi', 1, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21175, 'sheng_isv', 'wechat_app', 2, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21176, 'sheng_isv', 'wechat_h5', 3, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21177, 'sheng_isv', 'wechat_mini', 4, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21178, 'sheng_isv', 'wechat_barcode', 5, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21179, 'sheng_isv', 'alipay_qr', 6, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21180, 'sheng_isv', 'alipay_jsapi', 7, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21181, 'sheng_isv', 'alipay_app', 8, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21182, 'sheng_isv', 'alipay_h5', 9, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21183, 'sheng_isv', 'alipay_pc', 10, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21184, 'sheng_isv', 'alipay_barcode', 11, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21185, 'sheng_isv', 'union_qr', 12, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21186, 'sheng_isv', 'union_jsapi', 13, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21187, 'sheng_isv', 'union_h5', 14, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21188, 'sheng_isv', 'union_barcode', 15, false, 1, '2026-09-17 00:00:00+00', 0, 1, '2026-09-17 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21189, 'easy_pay', 'wechat_qr', 0, false, 1, '2026-09-18 00:00:00+00', 0, 1, '2026-09-18 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21190, 'easy_pay', 'alipay_qr', 1, false, 1, '2026-09-18 00:00:00+00', 0, 1, '2026-09-18 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21191, 'xingyi_pay', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21192, 'xingyi_pay', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21193, 'xingyi_pay', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21194, 'long_pay', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21195, 'long_pay', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21196, 'long_pay', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21197, 'yee_pay', 'aggregate_pay_qrcode', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21503, 'fubei_pay', 'union_qr', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21504, 'fubei_pay', 'wechat_jsapi', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21505, 'fubei_pay', 'wechat_mini', 4, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21506, 'fubei_pay', 'alipay_h5', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21213, 'shouqianba', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21214, 'shouqianba', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21215, 'shouqianba', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21216, 'allin_cloud', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21217, 'allin_cloud', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21218, 'allin_cloud', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21219, 'allin_cashier', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21220, 'allin_cashier', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21221, 'allin_cashier', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21222, 'allin_payfund', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21223, 'allin_payfund', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21224, 'allin_payfund', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21225, 'allin_direct', 'wechat_qr', 0, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21226, 'allin_direct', 'alipay_qr', 1, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21227, 'allin_direct', 'union_qr', 2, false, 1, '2026-09-19 00:00:00+00', 0, 1, '2026-09-19 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21228, 'fuyou_direct', 'wechat_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21229, 'fuyou_direct', 'wechat_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21230, 'fuyou_direct', 'wechat_mini', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21231, 'fuyou_direct', 'wechat_barcode', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21232, 'fuyou_direct', 'alipay_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21233, 'fuyou_direct', 'alipay_jsapi', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21234, 'fuyou_direct', 'alipay_barcode', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21235, 'fuyou_direct', 'union_qr', 7, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21236, 'fuyou_internet', 'wechat_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21237, 'fuyou_internet', 'wechat_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21238, 'fuyou_internet', 'wechat_mini', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21239, 'fuyou_internet', 'wechat_barcode', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21240, 'fuyou_internet', 'alipay_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21241, 'fuyou_internet', 'alipay_jsapi', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21242, 'fuyou_internet', 'alipay_barcode', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21243, 'fuyou_internet', 'union_qr', 7, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21244, 'fuyou_h5', 'wechat_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21245, 'fuyou_h5', 'wechat_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21246, 'fuyou_h5', 'wechat_mini', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21247, 'fuyou_h5', 'wechat_barcode', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21248, 'fuyou_h5', 'alipay_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21249, 'fuyou_h5', 'alipay_jsapi', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21250, 'fuyou_h5', 'alipay_barcode', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21251, 'fuyou_h5', 'union_qr', 7, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21507, 'jl_pay', 'wechat_barcode', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21253, 'sand_pay', 'wechat_qr', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21254, 'sand_pay', 'wechat_jsapi', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21255, 'sand_pay', 'wechat_mini', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21256, 'sand_pay', 'alipay_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21257, 'sand_pay', 'alipay_jsapi', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21258, 'yseqt_pay', 'wechat_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21259, 'yseqt_pay', 'wechat_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21508, 'jl_pay', 'alipay_barcode', 4, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21261, 'yseqt_pay', 'wechat_h5', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21262, 'yseqt_pay', 'wechat_mini', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21509, 'jl_pay', 'union_barcode', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21264, 'yseqt_pay', 'alipay_qr', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21265, 'yseqt_pay', 'alipay_jsapi', 7, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21270, 'yseqt_pay', 'union_qr', 12, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21271, 'yseqt_pay', 'union_jsapi', 13, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21274, 'huifu_ecny', 'aggregate_pay_qrcode', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21275, 'llian_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21276, 'llian_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21277, 'llian_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21278, 'llian_pay', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21279, 'llian_pay', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21280, 'llian_pay', 'union_jsapi', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21281, 'llian_pay', 'union_h5', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21292, 'jl_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21294, 'jl_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21296, 'jl_pay', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21298, 'heli_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21299, 'heli_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21300, 'heli_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21301, 'heli_pay', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21302, 'heli_pay', 'wechat_h5', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21304, 'fubei_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21306, 'epay_links', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21307, 'epay_links', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21308, 'epay_links', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21309, 'epay_links', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21310, 'epay_links', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21311, 'epay_links', 'union_h5', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21510, 'epay_links', 'wechat_mini', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21493, 'shouqianba', 'wechat_h5', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21459, 'lakala_moss', 'alipay_qr', 0, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21460, 'lakala_moss', 'alipay_jsapi', 1, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21461, 'lakala_moss', 'wechat_qr', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21462, 'lakala_moss', 'wechat_jsapi', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21463, 'fuyou_partner', 'alipay_qr', 0, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21464, 'fuyou_partner', 'alipay_jsapi', 1, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21465, 'fuyou_partner', 'alipay_barcode', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21466, 'fuyou_partner', 'wechat_qr', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21467, 'fuyou_partner', 'wechat_jsapi', 4, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21468, 'fuyou_partner', 'wechat_barcode', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21511, 'umf_pay', 'union_qr', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21312, 'cpcn_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21313, 'cpcn_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21314, 'cpcn_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21315, 'cpcn_pay', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21316, 'cpcn_pay', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21318, 'cpcn_pay', 'wechat_h5', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21319, 'baofu_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21320, 'baofu_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21321, 'baofu_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21322, 'baofu_pay', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21323, 'baofu_pay', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21333, 'yizhifubj_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21334, 'yizhifubj_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21335, 'yizhifubj_pay', 'alipay_pc', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21336, 'yizhifubj_pay', 'wechat_qr', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21337, 'yizhifubj_pay', 'wechat_jsapi', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21339, 'yizhifubj_pay', 'union_qr', 6, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21483, 'umf_pay', 'alipay_qr', 0, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21349, 'duolabao_pay', 'alipay_qr', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21350, 'duolabao_pay', 'alipay_jsapi', 1, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21351, 'duolabao_pay', 'wechat_qr', 2, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21352, 'duolabao_pay', 'wechat_jsapi', 3, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21353, 'duolabao_pay', 'union_qr', 4, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21354, 'duolabao_pay', 'union_h5', 5, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21485, 'umf_pay', 'wechat_qr', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21486, 'umf_pay', 'wechat_jsapi', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21487, 'yisheng_pay', 'alipay_qr', 0, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21488, 'yisheng_pay', 'alipay_jsapi', 1, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21489, 'yisheng_pay', 'wechat_qr', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21490, 'yisheng_pay', 'wechat_jsapi', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21494, 'sand_pay', 'union_qr', 6, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21491, 'huifu_ecny', 'ecny_qr', 1, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21495, 'xingyi_pay', 'wechat_jsapi', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21496, 'xingyi_pay', 'wechat_mini', 4, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21497, 'xingyi_pay', 'alipay_jsapi', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21498, 'xingyi_pay', 'wechat_barcode', 6, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21499, 'xingyi_pay', 'alipay_barcode', 7, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21500, 'xingyi_pay', 'union_barcode', 8, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21512, 'baofu_pay', 'aggregate_pay_qrcode', 5, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21513, 'baofu_pay', 'wechat_mini', 6, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21514, 'baofu_pay', 'wechat_barcode', 7, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21515, 'baofu_pay', 'alipay_barcode', 8, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21516, 'baofu_pay', 'union_jsapi', 9, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21517, 'youzan_pay', 'alipay_jsapi', 0, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21518, 'youzan_pay', 'wechat_jsapi', 1, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21519, 'youzan_pay', 'wechat_mini', 2, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21520, 'youzan_pay', 'wechat_h5', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21113, 'kuaiqian_pay', 'wechat_qr', 0, false, 1, '2026-07-05 23:19:01.978869+00', 0, 1, '2026-07-05 23:19:01.978869+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21492, 'kuaiqian_pay', 'aggregate_pay_qrcode', 3, false, 1, '2026-10-16 00:00:00+00', 0, 1, '2026-10-16 00:00:00+00');
INSERT INTO public.pay_md_product_capability (id, product_code, capability_code, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time) VALUES (21449, 'payssion', 'aggregate_pay_qrcode', 0, false, 1, '2026-10-15 00:00:00+00', 0, 1, '2026-10-15 00:00:00+00');

--
-- Data for Name: pay_md_provider; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001000, 'aggregate_pay', NULL, 0, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001001, 'wechat', NULL, 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001002, 'alipay', NULL, 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001003, 'union_pay', NULL, 3, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001004, 'visa', NULL, 4, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001005, 'mastercard', NULL, 5, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:55.128441+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001006, 'douyin', 'douyinPay', 60, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00', true, NULL);
INSERT INTO public.pay_md_provider (id, code, icon, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, enabled, description) VALUES (502001007, 'ecny', NULL, 61, false, NULL, NULL, 0, NULL, '2026-10-16 00:00:00+00', true, NULL);

--
-- Data for Name: pay_md_provider_method; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502001901, 'aggregate_pay', 'aggregate_pay_qrcode', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002001, 'wechat', 'wechat_jsapi', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002002, 'wechat', 'wechat_app', 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002003, 'wechat', 'wechat_h5', 3, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002004, 'wechat', 'wechat_qr', 4, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002005, 'wechat', 'wechat_mini', 5, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002006, 'wechat', 'wechat_barcode', 6, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002007, 'wechat', 'wechat_cashier', 7, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002008, 'alipay', 'alipay_barcode', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002010, 'alipay', 'alipay_app', 3, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002011, 'alipay', 'alipay_h5', 4, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002012, 'alipay', 'alipay_pc', 5, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002013, 'alipay', 'alipay_jsapi', 6, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002014, 'union_pay', 'union_qr', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002016, 'union_pay', 'union_h5', 3, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002017, 'union_pay', 'union_jsapi', 4, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002018, 'visa', 'visa_card_gateway', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002019, 'visa', 'visa_card_present', 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002020, 'mastercard', 'mastercard_card_gateway', 1, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002021, 'mastercard', 'mastercard_card_present', 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002022, 'douyin', 'douyin_qr', 1, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002023, 'douyin', 'douyin_jsapi', 2, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002024, 'douyin', 'douyin_h5', 3, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002025, 'douyin', 'douyin_app', 4, false, NULL, NULL, 0, NULL, '2026-06-15 00:00:00+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002009, 'alipay', 'alipay_qr', 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002015, 'union_pay', 'union_barcode', 2, false, NULL, NULL, 0, NULL, '2026-05-28 15:26:06.620977+00', NULL);
INSERT INTO public.pay_md_provider_method (id, provider, method, sort_no, deleted, last_modifier, last_modified_time, version, creator, create_time, description) VALUES (502002026, 'ecny', 'ecny_qr', 1, false, NULL, NULL, 0, NULL, '2026-10-16 00:00:00+00', NULL);

--
-- Data for Name: system_dict; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.system_dict (id, creator, create_time, last_modifier, last_modified_time, version, deleted, name, dict_type, code, remark, enable, internal, i18n_key) VALUES (308196335536967680, 1, '2026-04-30 11:15:28.565006+00', 1, '2026-04-30 11:15:28.565006+00', 0, false, '支付宝认证方式', 'common', 'alipay_auth_type', '支付宝接口认证方式', true, true, NULL);

--
-- Data for Name: system_dict_item; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.system_dict_item (id, dict_id, dict_code, code, sort_no, enable, remark, creator, create_time, last_modifier, last_modified_time, version, deleted, i18n_key) VALUES (308196335536967681, 308196335536967680, 'alipay_auth_type', 'public_key', 0, true, '使用公钥进行签名验证', 1, '2026-04-30 11:15:28.567585+00', 1, '2026-07-14 02:47:08.934408+00', 0, false, 'dict.alipay_auth_type.public_key');
INSERT INTO public.system_dict_item (id, dict_id, dict_code, code, sort_no, enable, remark, creator, create_time, last_modifier, last_modified_time, version, deleted, i18n_key) VALUES (308196335536967682, 308196335536967680, 'alipay_auth_type', 'cert', 1, true, '使用证书进行签名验证', 1, '2026-04-30 11:15:28.570843+00', 1, '2026-07-14 02:47:08.934408+00', 0, false, 'dict.alipay_auth_type.cert');

--
-- Data for Name: system_sensitive_word; Type: TABLE DATA; Schema: public; Owner: -
--

--
-- PostgreSQL database dump complete
--


-- ============================================================================
-- [3] 菜单种子（运营端/商户端菜单 + 内置角色绑定，重跑幂等重建）
-- ============================================================================

DELETE FROM public.iam_role_menu;
DELETE FROM public.iam_perm_menu;

-- ----------------------------
-- 菜单（权限树）
-- ----------------------------
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (1, NULL, NULL, 'admin', 'menu.dashboard', 'lucide:layout-dashboard', false, false, NULL, '/dashboard', '/workspace', -1, false, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-06-27 13:46:52.151771+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (3, NULL, NULL, 'admin', 'menu.system', 'lucide:sliders-horizontal', false, false, NULL, '/system', NULL, 0, true, false, 0, 1, 2, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-06-25 02:00:30.22348+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4, NULL, 'payment', 'admin', 'menu.platform', 'lucide:credit-card', false, false, NULL, '/payment', NULL, 3, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-05 16:00:00+00', '2026-07-13 13:02:20.694464+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (6, NULL, 'trade', 'admin', 'menu.trade', 'lucide:arrow-left-right', false, false, NULL, '/trade', '/trade/pay-trade', 4, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-05-24 16:00:00+00', '2026-07-17 06:18:15.479497+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (7, NULL, 'plugin', 'admin', 'menu.plugin', 'lucide:puzzle', false, false, NULL, '/plugin', '/plugin/easypay/order', 6, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (8, NULL, 'develop', 'admin', 'menu.develop', 'lucide:wrench', false, false, NULL, '/develop', NULL, 5, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-06-23 16:00:00+00', '2026-06-23 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (101, 1, 'dashboard:analytics', 'admin', 'menu.dashboard.analytics', 'lucide:area-chart', false, false, '/dashboard/analytics/index', '/analytics', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-03-20 03:11:13.134079+00', '2026-06-28 02:50:43.072618+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (102, 1, 'dashboard:workspace', 'admin', 'menu.dashboard.workspace', 'lucide:panels-top-left', false, false, '/dashboard/workspace/index', '/workspace', NULL, 1, false, true, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-03-20 03:11:13.134079+00', '2026-06-28 02:50:37.055128+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (301, 3, NULL, 'admin', 'menu.system.basic', 'lucide:boxes', false, false, NULL, '/system/basic', NULL, 1, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-06-25 02:00:30.236321+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (302, 3, NULL, 'admin', 'menu.system.log', 'lucide:file-text', false, false, NULL, '/system/log', NULL, 99, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-04-05 08:56:11.97756+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (304, 3, 'system:config', 'admin', 'menu.system.config', 'lucide:settings-2', false, false, NULL, '/system/config', NULL, 10, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-04 16:00:00+00', '2026-04-09 15:11:00.840153+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (305, 3, 'iam:perm', 'admin', 'menu.system.perm', 'lucide:shield', false, false, NULL, '/system/perm', NULL, 2, true, false, 1, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:00:00+00', '2026-04-09 15:10:44.651238+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (307, 3, 'system:monitor', 'admin', 'menu.system.monitor', 'lucide:monitor', false, false, NULL, '/system/monitor', NULL, 50, true, false, 1, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-10 16:00:00+00', '2026-04-12 12:53:45.790453+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (308, 3, 'system:notify', 'admin', 'menu.system.notify', 'lucide:bell', false, false, NULL, '/system/notify', '/system/notify/notice', 20, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-01 07:16:30.927645+00', '2026-07-01 07:16:30.927645+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (309, 308, 'system:notify:notice', 'admin', 'menu.system.notify.notice', 'lucide:megaphone', false, false, '/system/notify/notice/NoticeList', '/system/notify/notice', NULL, 20, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, '2026-06-24 16:00:00+00', '2026-06-24 16:00:00+00', NULL, false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (310, 308, 'system:notify:mail-record', 'admin', 'menu.system.notify.mailRecord', 'lucide:mail', false, false, '/system/notify/mail/MailRecordList', '/system/notify/mail-record', NULL, 30, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-27 04:10:39.742351+00', '2026-08-27 04:10:39.742351+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (311, 3, 'system:sensitive', 'admin', 'menu.system.sensitive', 'lucide:shield-ban', false, false, NULL, '/system/sensitive', NULL, 15, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-16 00:40:06.501938+00', '2026-07-16 00:40:06.501938+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (312, 308, 'system:notify:message', 'admin', 'menu.system.notify.message', 'lucide:message-square-text', false, false, '/system/notify/message/SentMessageList', '/system/notify/message', NULL, 22, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-17 00:00:00+00', '2026-11-17 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (313, 308, 'system:notify:mail-template', 'admin', 'menu.system.notify.mailTemplate', 'lucide:mail-plus', false, false, '/system/notify/mail/MailTemplateList', '/system/notify/mail-template', NULL, 25, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-10-05 00:00:00+00', '2026-10-05 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (401, 4, 'payment:platform', 'admin', 'menu.payment.platform', 'lucide:building', false, false, NULL, '/payment/platform', NULL, 10, true, false, 0, 1, 3, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-05 16:00:00+00', '2026-07-31 03:18:17.020454+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (404, NULL, 'merchant', 'admin', 'menu.merchant', 'lucide:store', false, false, NULL, '/payment/merchant', NULL, 3.5, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-04-05 16:00:00+00', '2026-07-13 13:12:49.514288+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (405, 4, 'payment:config', 'admin', 'menu.payment.config', 'lucide:settings-2', false, false, NULL, '/payment/config', NULL, 50, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-06-14 00:00:00+00', '2026-07-31 03:18:17.016499+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (406, 4, 'payment:risk', 'admin', 'menu.payment.security', 'lucide:shield-alert', false, false, NULL, '/payment/risk', NULL, 60, true, false, 0, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-15 00:00:00+00', '2026-07-31 03:18:17.027286+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (409, 4, 'payment:app', 'admin', 'menu.payment.app', 'lucide:layout-grid', false, false, NULL, '/payment/app', NULL, 30, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-31 03:18:16.99898+00', '2026-07-31 03:18:16.99898+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (601, 610, 'trade:order', 'admin', 'menu.trade.normalPay', 'lucide:credit-card', false, false, '/payment/order/NormalOrderList', '/trade/pay-order/normal', NULL, 1, false, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-05-24 16:00:00+00', '2026-07-17 06:18:15.466267+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (602, 6, 'trade:fund', 'admin', 'menu.trade.payTrade', 'lucide:arrow-left-right', false, false, '/payment/order/PayTradeList', '/trade/pay-trade', NULL, 1, true, false, NULL, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-01 15:09:04.769906+00', '2026-07-17 06:18:15.474015+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (603, 6, 'trade:refund', 'admin', 'menu.trade.refundOrder', 'lucide:rotate-ccw', false, false, '/payment/order/RefundOrderList', '/trade/refund-order', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-03 16:00:00+00', '2026-07-17 06:18:15.476169+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (604, 610, 'trade:gateway-order', 'admin', 'menu.trade.gatewayOrder', 'lucide:store', false, false, '/payment/order/GatewayOrderList', '/trade/pay-order/gateway', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-17 06:18:15.468829+00', '2026-07-17 06:18:15.47158+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (605, 607, 'trade:mch-notice', 'admin', 'menu.trade.mchNotice', 'lucide:bell-ring', false, false, '/payment/notice/MchNoticeTaskList', '/trade/record/mch-notice', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-21 03:00:00+00', '2026-07-21 06:30:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (606, 607, 'trade:callback-record', 'admin', 'menu.trade.callbackRecord', 'lucide:inbox', false, false, '/payment/record/PayCallbackRecordList', '/trade/record/callback-record', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-21 06:00:00+00', '2026-07-21 06:30:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (607, NULL, 'trade:record', 'admin', 'menu.trade.record', 'lucide:scroll-text', false, false, NULL, '/trade/record', '/trade/record/mch-notice', 4.5, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-21 06:30:00+00', '2026-07-21 06:45:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (608, 650, 'trade:alloc', 'admin', 'menu.trade.allocOrder', 'lucide:receipt-text', false, false, '/payment/order/AllocOrderList', '/trade/alloc-order', NULL, 1, true, false, 1, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-28 05:58:49.131979+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (610, 6, 'trade:pay-order', 'admin', 'menu.trade.payOrder', 'lucide:receipt', false, false, NULL, '/trade/pay-order', '/trade/pay-order/normal', 2, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-17 06:18:15.454191+00', '2026-07-17 06:18:15.463823+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (611, NULL, 'trade:transfer', 'admin', 'menu.trade.transfer', 'lucide:send', false, false, NULL, '/trade/transfer', '/trade/transfer/wechat', 4.3, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (612, 640, 'trade:abnormal-order', 'admin', 'menu.trade.abnormalOrder', 'lucide:triangle-alert', false, false, '/payment/order/AbnormalOrderList', '/trade/abnormal-order', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-29 16:00:00+00', '2026-11-28 08:26:45.880143+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (613, 6, 'trade:fund-flow', 'admin', 'menu.trade.fundFlow', 'lucide:coins', false, false, '/payment/record/FundFlowList', '/trade/record/fund-flow', NULL, 4, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-29 16:00:00+00', '2026-08-29 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (618, 640, 'trade:complaint', 'admin', 'menu.complaint.ticket', 'lucide:message-square-warning', false, false, '/payment/order/ComplaintList', '/trade/complaint', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (619, 618, 'trade:complaint', 'admin', 'menu.complaint.ticket', 'lucide:message-square-warning', true, false, '/payment/order/ComplaintList', '/trade/complaint/channel', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-30 00:00:00+00', '2026-11-30 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (640, NULL, 'complaint', 'admin', 'menu.complaint', 'lucide:message-square-warning', false, false, NULL, '/trade/complaints', '/trade/abnormal-order', 4.6, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (650, NULL, 'trade:alloc', 'admin', 'menu.trade.alloc', 'lucide:split', false, false, NULL, '/alloc', '/trade/alloc-order', 4.2, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-28 04:22:56.206631+00', '2026-11-28 04:22:56.206631+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (651, 650, 'trade:alloc', 'admin', 'menu.trade.allocGroup', 'lucide:users', false, false, '/payment/alloc/AllocGroupList', '/alloc/group', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 04:22:56.206631+00', '2026-11-28 04:22:56.206631+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (653, 650, 'trade:alloc', 'admin', 'menu.trade.allocReceiver', 'lucide:users', true, false, '/payment/alloc/AllocReceiverList', '/alloc/receiver', NULL, 4, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (654, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.wechatDirect', 'lucide:users', true, false, '/payment/channel/wechat/direct/AllocGroupList', '/payment/channel/wechat/direct/alloc-group', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (655, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.wechatIsv', 'lucide:users', true, false, '/payment/channel/wechat/isv/AllocGroupList', '/payment/channel/wechat/isv/alloc-group', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (656, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.alipayDirect', 'lucide:users', true, false, '/payment/channel/alipay/direct/AllocGroupList', '/payment/channel/alipay/direct/alloc-group', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (657, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.alipayIsv', 'lucide:users', true, false, '/payment/channel/alipay/isv/AllocGroupList', '/payment/channel/alipay/isv/alloc-group', NULL, 4, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (658, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.douyinDirect', 'lucide:users', true, false, '/payment/channel/douyin/direct/AllocGroupList', '/payment/channel/douyin/direct/alloc-group', NULL, 5, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (659, 651, 'trade:alloc', 'admin', 'menu.trade.allocGroup.mock', 'lucide:users', true, false, '/payment/channel/mock/direct/AllocGroupList', '/payment/channel/mock/direct/alloc-group', NULL, 6, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (660, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.wechatDirect', 'lucide:users', true, false, '/payment/channel/wechat/direct/AllocReceiverList', '/payment/channel/wechat/direct/alloc-receiver', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (661, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.wechatIsv', 'lucide:users', true, false, '/payment/channel/wechat/isv/AllocReceiverList', '/payment/channel/wechat/isv/alloc-receiver', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (662, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.alipayDirect', 'lucide:users', true, false, '/payment/channel/alipay/direct/AllocReceiverList', '/payment/channel/alipay/direct/alloc-receiver', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (663, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.alipayIsv', 'lucide:users', true, false, '/payment/channel/alipay/isv/AllocReceiverList', '/payment/channel/alipay/isv/alloc-receiver', NULL, 4, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (664, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.douyinDirect', 'lucide:users', true, false, '/payment/channel/douyin/direct/AllocReceiverList', '/payment/channel/douyin/direct/alloc-receiver', NULL, 5, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (665, 653, 'trade:alloc', 'admin', 'menu.trade.allocReceiver.mock', 'lucide:users', true, false, '/payment/channel/mock/AllocReceiverList', '/payment/channel/mock/alloc-receiver', NULL, 6, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (701, 7, NULL, 'admin', 'menu.plugin.easypay', 'lucide:plug', false, false, NULL, '/plugin/easypay', '/plugin/easypay/order', 1, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (702, 7, 'plugin:ai', 'admin', 'menu.plugin.ai', NULL, true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-19 08:30:18.102652+00', '2026-11-19 08:30:18.102652+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (801, 8, 'develop:trade', 'admin', 'menu.develop.trade', 'lucide:credit-card', false, false, '/payment/develop/trade/DevelopTrade', '/develop/trade', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-23 16:00:00+00', '2026-06-23 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (802, 8, 'develop:sign', 'admin', 'menu.develop.sign', 'lucide:pen-tool', false, false, '/payment/develop/sign/DevelopSign', '/develop/sign', NULL, 4, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-23 16:00:00+00', '2026-06-23 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (803, 8, 'develop:auth', 'admin', 'menu.develop.auth', 'lucide:shield-check', false, false, '/payment/develop/auth/ChannelAuth', '/develop/auth', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-09 16:00:00+00', '2026-07-09 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (804, 8, 'develop:gateway', 'admin', 'menu.develop.gateway', 'lucide:globe', false, false, '/payment/develop/gateway/DevelopGateway', '/develop/gateway', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-16 16:00:00+00', '2026-07-16 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (901, 920, 'device:qrcode', 'admin', 'menu.device.qrcode', 'lucide:qr-code', false, false, '/payment/device/qrcode/DeviceQrCode', '/device/qrcode', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-25 01:21:34.634639+00', '2026-11-05 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (905, 4040130, 'merchant:terminal', 'admin', 'menu.payment.merchant.terminal', NULL, true, false, '/payment/device/terminal/system/SystemTerminalList', '/payment/device/terminal/system', NULL, 16, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-17 00:00:00+00', '2026-07-22 13:50:46.597022+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (914, 920, 'merchant:terminal', 'admin', 'menu.payment.merchant.terminal', 'lucide:monitor', false, false, '/payment/device/terminal/overview/MerchantTerminalOverview', '/device/merchant-terminal', NULL, 3, false, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-07 08:14:10.99956+00', '2026-11-07 08:14:10.99956+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (917, 920, 'device:virtual', 'admin', 'menu.device.virtual', 'lucide:smartphone', false, false, '/payment/device/virtual/VirtualDeviceList', '/device/virtual', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-10-24 00:00:00+00', '2026-11-05 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (920, NULL, 'device', 'admin', 'menu.device', 'lucide:hard-drive', false, false, NULL, '/device', '/device/qrcode', 4.5, false, false, 1, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-05 00:00:00+00', '2026-11-05 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30101, 301, 'system:dict', 'admin', 'menu.system.basic.dict', 'lucide:book-open', false, false, '/system/basic/dict/DictList', '/system/basic/dict', NULL, 1, true, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-06-25 02:00:30.243488+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30102, 301, 'iam:menu', 'admin', 'menu.system.perm.menu', 'lucide:panel-top', false, false, '/iam/perm/menu/MenuList', '/system/basic/menu', NULL, 0, true, false, 0, 1, 3, false, 'menu', NULL, NULL, NULL, '', '', '2026-03-20 03:11:13.134079+00', '2026-06-27 10:29:51.371435+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30103, 305, 'iam:role', 'admin', 'menu.system.perm.role', 'lucide:shield-user', false, false, '/iam/perm/role/RoleList', '/iam/perm/role', NULL, 3, true, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-03-20 03:11:13.134079+00', '2026-06-25 02:00:30.246504+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30201, 302, 'system:log:login', 'admin', 'menu.system.log.login', 'lucide:log-in', false, false, '/system/log/login/LoginLogList', '/system/log/login', NULL, 1, true, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-03-30 15:25:09.855555+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30202, 302, 'system:log:operate', 'admin', 'menu.system.log.operate', 'lucide:activity', false, false, '/system/log/operate/OperateLogList', '/system/log/operate', NULL, 2, true, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-03-20 03:11:13.134079+00', '2026-03-30 15:24:57.076166+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30203, 302, 'system:log:unipay', 'admin', 'menu.system.log.unipay', 'lucide:webhook', false, false, '/system/log/unipay/UnipayApiLogList', '/system/log/unipay', NULL, 3, true, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-17 00:00:00+00', '2026-07-17 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30402, 304, 'system:platform-config', 'admin', 'menu.system.config.platform', 'lucide:settings', false, false, '/system/config/platform/PlatformConfig', '/system/config/platform', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-04-07 16:00:00+00', '2026-07-13 13:17:21.921261+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30403, 301, 'system:protocol', 'admin', 'menu.system.basic.protocol', 'lucide:file-text', false, false, '/system/basic/protocol/UserProtocolList', '/system/basic/protocol', NULL, 2, true, false, 1, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-24 10:32:13.183371+00', '2026-07-16 08:43:35.038937+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30501, 305, 'iam:user', 'admin', 'menu.system.perm.user', 'lucide:users-round', false, false, '/iam/user/UserList', '/iam/user', NULL, 10, true, false, 1, 1, 4, false, 'menu', NULL, NULL, NULL, '', '', '2026-03-31 00:23:04.37507+00', '2026-07-13 02:15:41.494775+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30601, 307, 'system:file', 'admin', 'menu.system.monitor.file', 'lucide:files', false, false, '/system/monitor/file/PlatformFileList', '/system/monitor/file', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-04-09 16:00:00+00', '2026-06-25 02:43:43.71511+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30701, 307, 'iam:login-security', 'admin', 'menu.system.monitor.login-security', 'lucide:users', false, false, '/system/monitor/login-security/LoginSecurityList', '/system/monitor/login-security', NULL, 1, true, false, 1, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-04-11 16:00:00+00', '2026-12-05 09:09:35.517799+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (30702, 307, 'system:job', 'admin', 'menu.system.monitor.job', 'lucide:timer', false, false, '/system/monitor/job/JobMonitor', '/system/monitor/job', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-12-19 09:36:13.957189+00', '2026-12-19 09:36:13.957189+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (31101, 311, 'system:sensitive-word', 'admin', 'menu.system.sensitive.word', 'lucide:book-x', false, false, '/system/sensitive-word/SensitiveWordList', '/system/sensitive/word', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-16 00:40:06.511319+00', '2026-07-16 00:40:06.511319+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (31102, 311, 'system:sensitive-word-hit', 'admin', 'menu.system.sensitive.hit', 'lucide:scan-search', false, false, '/system/sensitive-word/SensitiveWordHitList', '/system/sensitive/hit', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-16 00:40:06.51532+00', '2026-07-16 00:40:06.51532+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40101, 401, 'payment:platform:product', 'admin', 'menu.payment.platform.product', 'lucide:package', false, false, '/payment/masterdata/product/PayProductList', '/payment/platform/product', NULL, 2, true, false, 1, 1, 3, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-04-23 16:00:00+00', '2026-05-28 06:25:42.892396+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40102, 401, 'payment:platform:pay-method', 'admin', 'menu.payment.platform.provider', 'lucide:list-tree', false, false, '/payment/masterdata/provider/PayMethodList', '/payment/platform/pay-method', NULL, 1, true, false, 1, 1, 5, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-05-27 20:18:01.383008+00', '2026-05-30 08:21:19.464024+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40103, 401, 'payment:platform:pay-channel', 'admin', 'menu.payment.platform.channel', 'lucide:radio-tower', false, false, '/payment/masterdata/channel/PayChannelList', '/payment/platform/pay-channel', NULL, 0, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-05-28 16:00:00+00', '2026-06-27 13:01:24.315365+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40104, 401, 'payment:platform:capability', 'admin', 'menu.payment.platform.capability', 'lucide:zap', false, false, '/payment/masterdata/capability/PayCapabilityList', '/payment/platform/pay-capability', NULL, 3, true, false, 1, 1, 4, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-05-26 16:00:00+00', '2026-05-28 06:43:27.505831+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40105, 4, 'payment:config:product-config', 'admin', 'menu.payment.config.productConfig', 'lucide:layers', false, false, '/payment/config/product/ProductConfig', '/payment/config/product', NULL, 20, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-13 00:00:00+00', '2026-07-31 03:18:17.022986+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40106, 409, 'payment:wx:platform-app', 'admin', 'menu.payment.wx.app', 'lucide:message-circle', false, false, '/payment/wx/WxAppHub', '/payment/wx/app', NULL, 10, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-23 13:44:05.953634+00', '2026-07-31 03:18:17.00789+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40107, 40106, 'payment:wx:mch-app', 'admin', 'menu.payment.wx.mchApp', NULL, true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-23 13:44:05.963399+00', '2026-07-23 14:32:14.494862+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40108, 409, 'payment:douyin:platform-app', 'admin', 'menu.payment.douyin.app', 'lucide:music-2', false, false, '/payment/douyin/DyAppHub', '/payment/douyin/app', NULL, 20, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-28 14:00:00+00', '2026-07-31 03:18:17.0111+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40109, 40108, 'payment:douyin:mch-app', 'admin', 'menu.payment.douyin.mchApp', NULL, true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-28 14:00:00+00', '2026-07-28 14:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40401, 404, 'merchant:info', 'admin', 'menu.payment.merchant.list', 'lucide:shopping-bag', false, false, '/payment/merchant/info/MerchantList', '/payment/merchant/info', NULL, 1, true, false, 1, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-04-13 16:00:00+00', '2026-06-25 02:00:30.290399+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40402, 404, 'channel:merchant', 'admin', 'menu.payment.merchant.channelMerchant.global', 'lucide:repeat', false, false, '/payment/global/channel-merchant-global/ChannelMerchantGlobalList', '/payment/global/channel-merchants', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-13 13:12:31.180398+00', '2026-07-22 13:50:46.629357+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40501, 40105, 'payment:config:product-detail', 'admin', 'menu.payment.config.detail', NULL, true, false, '/payment/config/product/detail/ProductDetailDispatch', '/payment/product-detail', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-06-14 00:00:00+00', '2026-06-27 13:01:24.321883+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40502, 40508, 'payment:isv', 'admin', 'menu.payment.config.alipayApp', NULL, true, false, '/payment/channel/alipay/manage/app/AlipayIsvAppManage', '/payment/config/product/app-manage', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-06-14 00:00:00+00', '2026-07-11 03:37:15.43231+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40504, 405, 'payment:config:mobile-app', 'admin', 'menu.payment.config.mobileApp', 'lucide:smartphone', false, false, '/payment/config/mobile-app/MobileAppConfig', '/payment/config/mobile-app', NULL, 10, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-05 00:00:00+00', '2026-07-31 03:18:17.013352+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40505, 40504, 'payment:config:mobile-app-detail', 'admin', 'menu.payment.config.mobileAppDetail', NULL, true, false, '/payment/config/mobile-app/detail/MobileAppDetail', '/payment/config/mobile-app/detail/:appType', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-05 00:00:00+00', '2026-07-22 13:50:46.655058+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40506, 40508, 'payment:isv', 'admin', 'menu.payment.lakala.config', NULL, true, false, '/payment/channel/lakala/manage/LakalaManage', '/payment/config/product/lakala-manage', NULL, 5, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-05 00:00:00+00', '2026-07-11 03:37:15.43231+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40507, 405, 'payment:config:wx-verify', 'admin', 'menu.payment.config.wxVerify', 'lucide:shield-check', false, false, '/payment/config/wx-verify/PlatformWxDomainVerifyList', '/payment/config/wx-verify', NULL, 20, true, false, 1, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-09 16:00:00+00', '2026-07-31 03:18:17.018417+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40508, 40105, NULL, 'admin', 'menu.payment.config.group.channelIsv', 'lucide:server', true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'subpage_group', NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:37:15.421585+00', '2026-07-13 10:13:20.806797+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40583, 40402, 'channel:merchant:create', 'admin', 'menu.payment.merchant.channelMerchant.create', NULL, true, false, '/payment/global/channel-merchant/ChannelMerchantCreate', '/payment/global/channel-merchant/create-global', NULL, 10, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-10-10 00:00:00+00', '2026-10-10 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40584, 40402, 'channel:merchant:detail', 'admin', 'menu.payment.merchant.channelMerchant.detail', NULL, true, false, '/payment/global/channel-merchant/detail/ChannelMerchantDetailDispatch', '/payment/global/channel-merchant/detail-global', NULL, 11, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-09-26 00:00:00+00', '2026-09-26 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40601, 406, 'payment:risk:blacklist', 'admin', 'menu.payment.security.blacklist', 'lucide:ban', false, false, '/payment/risk/blacklist/PayBlacklistList', '/payment/risk/blacklist', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-15 00:00:00+00', '2026-07-15 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40602, 406, 'payment:risk:hit', 'admin', 'menu.payment.security.hit', 'lucide:triangle-alert', false, false, '/payment/risk/hit/PayRiskHitList', '/payment/risk/hit', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-15 00:00:00+00', '2026-07-15 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40603, 406, 'payment:risk:security', 'admin', 'menu.payment.security.api', 'lucide:lock-keyhole', false, false, '/payment/risk/security/ApiSecurityConfig', '/payment/risk/api-security', NULL, 0, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-06 01:05:45.367566+00', '2026-08-27 09:32:24.858536+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (40604, 406, 'payment:risk:security', 'admin', 'menu.payment.security.riskStrategy', 'lucide:shield-alert', false, false, '/payment/risk/security/RiskStrategy', '/payment/risk/strategy', NULL, 0.5, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-06 01:05:45.376446+00', '2026-08-27 09:32:24.858536+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61101, 61106, 'trade:transfer:wechat', 'admin', 'menu.trade.transfer.wechat', 'lucide:message-circle', false, true, '/payment/transfer/WechatTransferList', '/trade/transfer/wechat', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61102, 61106, 'trade:transfer:alipay', 'admin', 'menu.trade.transfer.alipay', 'lucide:credit-card', false, true, '/payment/transfer/AlipayTransferList', '/trade/transfer/alipay', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61103, 61106, 'trade:transfer:douyin', 'admin', 'menu.trade.transfer.douyin', 'lucide:clapperboard', false, true, '/payment/transfer/DouyinTransferList', '/trade/transfer/douyin', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61104, 611, 'trade:transfer:trade', 'admin', 'menu.trade.transfer.trade', 'lucide:list-ordered', false, true, '/payment/transfer/TransferTradeList', '/trade/transfer/trade', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61105, 611, 'trade:transfer:create', 'admin', 'menu.trade.transfer.create', 'lucide:plus-circle', false, false, '/payment/transfer/TransferCreate', '/trade/transfer/create', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-05 12:13:20.606538+00', '2026-08-05 12:13:20.606538+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (61106, 611, 'trade:transfer:channel', 'admin', 'menu.trade.transfer.channel', 'lucide:layers', false, false, NULL, '/trade/transfer/channel', '/trade/transfer/channel/wechat', 3, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-05 12:50:41.670351+00', '2026-08-05 12:50:41.670351+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (70101, 701, 'plugin:easypay-order', 'admin', 'menu.plugin.easypay.order', 'lucide:credit-card', false, false, '/plugin/easypay/EasyPayOrderList', '/plugin/easypay/order', NULL, 1, true, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (70102, 701, 'plugin:easypay-refund', 'admin', 'menu.plugin.easypay.refund', 'lucide:undo-2', false, false, '/plugin/easypay/EasyPayRefundOrderList', '/plugin/easypay/refund-order', NULL, 2, true, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91001, NULL, NULL, 'merchant', 'menu.dashboard', 'lucide:layout-dashboard', false, false, NULL, '/dashboard', '/workspace', -1, false, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-23 02:30:21.982361+00', '2026-07-23 02:30:21.982361+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91002, 91001, 'dashboard:workspace', 'merchant', 'menu.dashboard.workspace', 'lucide:panels-top-left', false, false, '/dashboard/workspace/index', '/workspace', NULL, 1, false, true, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 02:30:21.991345+00', '2026-07-23 02:30:21.991345+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91003, 91001, 'dashboard:analytics', 'merchant', 'menu.dashboard.analytics', 'lucide:area-chart', false, false, '/dashboard/analytics/index', '/analytics', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 02:30:21.994392+00', '2026-07-23 02:30:21.994392+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91004, 91001, 'dashboard:functions', 'merchant', 'menu.dashboard.functions', 'lucide:layout-grid', false, false, '/dashboard/functions/index', '/functions', NULL, 3, false, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-23 00:00:00+00', '2026-11-23 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91100, NULL, 'trade', 'merchant', 'menu.trade', 'lucide:arrow-left-right', false, false, NULL, '/trade', '/trade/pay-trade', 3, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-23 03:48:14.886531+00', '2026-07-23 06:44:16.725707+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91101, 91100, 'trade:fund', 'merchant', 'menu.trade.payTrade', 'lucide:arrow-left-right', false, false, '/payment/order/PayTradeList', '/trade/pay-trade', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-23 03:48:14.896997+00', '2026-07-23 06:44:16.735074+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91103, 91100, 'trade:refund', 'merchant', 'menu.trade.refundOrder', 'lucide:rotate-ccw', false, false, '/payment/order/RefundOrderList', '/trade/refund-order', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-23 03:48:14.903907+00', '2026-07-23 06:44:16.737803+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91110, 91100, 'trade:pay-order', 'merchant', 'menu.trade.payOrder', 'lucide:receipt', false, false, NULL, '/trade/pay-order', '/trade/pay-order/normal', 2, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-01 01:15:14.072785+00', '2026-08-01 01:15:14.072785+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91111, 91110, 'trade:order', 'merchant', 'menu.trade.normalPay', 'lucide:file-text', false, false, '/payment/order/NormalOrderList', '/trade/pay-order/normal', NULL, 1, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.645988+00', '2026-07-23 09:32:12.645988+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91112, 91110, 'trade:gateway-order', 'merchant', 'menu.trade.gatewayOrder', 'lucide:globe', false, false, '/payment/order/GatewayOrderList', '/trade/pay-order/gateway', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.648789+00', '2026-07-23 09:32:12.648789+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91120, NULL, 'trade:transfer', 'merchant', 'menu.trade.transfer', 'lucide:send', false, false, NULL, '/trade/transfer', '/trade/transfer/wechat', 3.5, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91121, 91126, 'trade:transfer:wechat', 'merchant', 'menu.trade.transfer.wechat', 'lucide:message-circle', false, true, '/payment/transfer/WechatTransferList', '/trade/transfer/wechat', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91122, 91126, 'trade:transfer:alipay', 'merchant', 'menu.trade.transfer.alipay', 'lucide:credit-card', false, true, '/payment/transfer/AlipayTransferList', '/trade/transfer/alipay', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91123, 91126, 'trade:transfer:douyin', 'merchant', 'menu.trade.transfer.douyin', 'lucide:clapperboard', false, true, '/payment/transfer/DouyinTransferList', '/trade/transfer/douyin', NULL, 3, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91124, 91120, 'trade:transfer:trade', 'merchant', 'menu.trade.transfer.trade', 'lucide:list-ordered', false, true, '/payment/transfer/TransferTradeList', '/trade/transfer/trade', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-04 16:00:00+00', '2026-08-04 16:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91125, 91120, 'trade:transfer:create', 'merchant', 'menu.trade.transfer.create', 'lucide:plus-circle', false, false, '/payment/transfer/TransferCreate', '/trade/transfer/create', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-05 12:13:20.608919+00', '2026-08-05 12:13:20.608919+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91126, 91120, 'trade:transfer:channel', 'merchant', 'menu.trade.transfer.channel', 'lucide:layers', false, false, NULL, '/trade/transfer/channel', '/trade/transfer/channel/wechat', 3, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-05 12:50:41.679227+00', '2026-08-05 12:50:41.679227+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91127, 91170, 'trade:alloc', 'merchant', 'menu.trade.allocOrder', 'lucide:receipt-text', false, false, '/payment/order/AllocOrderList', '/trade/alloc-order', NULL, 1, true, false, 1, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, NULL, '2026-11-28 05:58:49.131979+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91128, 91310, 'trade:abnormal-order', 'merchant', 'menu.trade.abnormalOrder', 'lucide:triangle-alert', false, false, '/payment/order/AbnormalOrderList', '/trade/abnormal-order', NULL, 1, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-29 16:00:00+00', '2026-11-28 08:26:45.880143+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91129, 91310, 'trade:complaint', 'merchant', 'menu.complaint.ticket', 'lucide:message-square-warning', false, false, '/payment/order/ComplaintList', '/trade/complaint', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91130, 91129, 'trade:complaint', 'merchant', 'menu.complaint.ticket', 'lucide:message-square-warning', true, false, '/payment/order/ComplaintList', '/trade/complaint/channel', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-30 00:00:00+00', '2026-11-30 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91170, NULL, 'trade:alloc', 'merchant', 'menu.trade.alloc', 'lucide:split', false, false, NULL, '/alloc', '/trade/alloc-order', 3.4, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-28 04:22:56.206631+00', '2026-11-28 04:22:56.206631+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91171, 91170, 'trade:alloc', 'merchant', 'menu.trade.allocGroup', 'lucide:users', false, false, '/payment/alloc/AllocGroupList', '/alloc/group', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 04:22:56.206631+00', '2026-11-28 04:22:56.206631+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91173, 91170, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver', 'lucide:users', false, false, '/payment/alloc/AllocReceiverList', '/alloc/receiver', NULL, 4, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91180, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.wechatDirect', 'lucide:users', true, false, '/payment/channel/wechat/direct/AllocReceiverList', '/payment/channel/wechat/direct/alloc-receiver', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91181, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.wechatIsv', 'lucide:users', true, false, '/payment/channel/wechat/isv/AllocReceiverList', '/payment/channel/wechat/isv/alloc-receiver', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91182, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.alipayDirect', 'lucide:users', true, false, '/payment/channel/alipay/direct/AllocReceiverList', '/payment/channel/alipay/direct/alloc-receiver', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91183, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.alipayIsv', 'lucide:users', true, false, '/payment/channel/alipay/isv/AllocReceiverList', '/payment/channel/alipay/isv/alloc-receiver', NULL, 4, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91184, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.douyinDirect', 'lucide:users', true, false, '/payment/channel/douyin/direct/AllocReceiverList', '/payment/channel/douyin/direct/alloc-receiver', NULL, 5, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91185, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.wechatDirect', 'lucide:users', true, false, '/payment/channel/wechat/direct/AllocGroupList', '/payment/channel/wechat/direct/alloc-group', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91186, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.wechatIsv', 'lucide:users', true, false, '/payment/channel/wechat/isv/AllocGroupList', '/payment/channel/wechat/isv/alloc-group', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91187, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.alipayDirect', 'lucide:users', true, false, '/payment/channel/alipay/direct/AllocGroupList', '/payment/channel/alipay/direct/alloc-group', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91188, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.alipayIsv', 'lucide:users', true, false, '/payment/channel/alipay/isv/AllocGroupList', '/payment/channel/alipay/isv/alloc-group', NULL, 4, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91189, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.douyinDirect', 'lucide:users', true, false, '/payment/channel/douyin/direct/AllocGroupList', '/payment/channel/douyin/direct/alloc-group', NULL, 5, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91190, 91171, 'trade:alloc', 'merchant', 'menu.trade.allocGroup.mock', 'lucide:users', true, false, '/payment/channel/mock/direct/AllocGroupList', '/payment/channel/mock/direct/alloc-group', NULL, 6, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91191, 91173, 'trade:alloc', 'merchant', 'menu.trade.allocReceiver.mock', 'lucide:users', true, false, '/payment/channel/mock/AllocReceiverList', '/payment/channel/mock/alloc-receiver', NULL, 6, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91200, NULL, 'trade:record', 'merchant', 'menu.trade.record', 'lucide:scroll-text', false, false, NULL, '/trade/record', '/trade/record/mch-notice', 4, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-23 09:32:12.651967+00', '2026-07-23 09:32:12.651967+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91201, 91200, 'trade:mch-notice', 'merchant', 'menu.trade.mchNotice', 'lucide:bell-ring', false, false, '/payment/notice/MchNoticeTaskList', '/trade/record/mch-notice', NULL, 1, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.655107+00', '2026-07-23 09:32:12.655107+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91202, 91200, 'trade:callback-record', 'merchant', 'menu.trade.callbackRecord', 'lucide:inbox', false, false, '/payment/record/PayCallbackRecordList', '/trade/record/callback-record', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.658982+00', '2026-07-23 09:32:12.658982+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91203, 91100, 'trade:fund-flow', 'merchant', 'menu.trade.fundFlow', 'lucide:coins', false, false, '/payment/record/FundFlowList', '/trade/record/fund-flow', NULL, 4, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-08-29 16:00:00+00', '2026-08-30 14:15:30.039614+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91204, 91800, 'trade:unipay-log', 'merchant', 'menu.trade.unipayLog', 'lucide:file-clock', false, false, '/payment/record/UnipayApiLogList', '/trade/unipay-log', NULL, 3, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-10-10 00:00:00+00', '2026-11-28 08:34:32.432773+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91300, NULL, NULL, 'merchant', 'menu.mch.center', 'lucide:building-2', false, false, NULL, '/mch-center', '/mch/info', 1, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-23 09:32:12.662617+00', '2026-07-23 09:32:12.662617+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91301, 91416, 'merchant:info', 'merchant', 'menu.payment.merchant.profile', 'lucide:badge-info', false, false, '/payment/merchant/info/MchInfoManage', '/mch/info', NULL, 1, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.665593+00', '2026-09-01 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91302, 91416, 'merchant:user', 'merchant', 'menu.payment.merchant.user', 'lucide:users', false, false, '/payment/merchant/user/MerchantUserList', '/mch/user', NULL, 3, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.669009+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91303, 91416, 'merchant:store', 'merchant', 'menu.payment.merchant.store', 'lucide:store', false, false, '/payment/merchant/store/MchStoreInfoList', '/mch/store', NULL, 4, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.671534+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91304, 91432, 'merchant:terminal', 'merchant', 'menu.payment.merchant.terminal', 'lucide:monitor', false, false, '/payment/device/terminal/system/SystemTerminalList', '/mch/device/terminal', NULL, 3, true, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.67447+00', '2026-11-06 14:22:50.567803+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91305, 91422, 'merchant:wx-verify', 'merchant', 'menu.payment.merchant.wxVerify', 'lucide:shield-check', false, false, '/payment/merchant/wx-verify/MchWxDomainVerifyList', '/mch/wx-verify', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-24 14:17:59.251093+00', '2026-09-01 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91306, 91432, 'device:qrcode', 'merchant', 'menu.payment.merchant.qrcode', 'lucide:qr-code', false, false, '/payment/device/qrcode/DeviceQrCodeList', '/mch/device/qrcode', NULL, 1, true, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-08-30 13:29:24.997646+00', '2026-11-06 14:22:50.567803+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91308, 91432, 'device:virtual', 'merchant', 'menu.device.virtual', 'lucide:speaker', false, false, '/payment/device/virtual/MchVirtualDeviceList', '/mch/device/virtual', NULL, 2, true, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-10-24 00:00:00+00', '2026-11-06 14:27:22.503647+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91310, NULL, 'complaint', 'merchant', 'menu.complaint', 'lucide:message-square-warning', false, false, NULL, '/trade/complaints', '/trade/abnormal-order', 4.2, true, false, 1, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-28 00:00:00+00', '2026-11-28 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91401, 91417, 'merchant:app', 'merchant', 'menu.payment.merchant.app', 'lucide:app-window', false, false, '/payment/merchant/app/MchAppInfoList', '/mch/app', NULL, 1, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.681008+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91402, 91416, 'channel:merchant', 'merchant', 'menu.payment.merchant.channelMerchant', 'lucide:store', false, false, '/payment/channel-merchant/ChannelMerchantList', '/mch/channel-merchant', NULL, 2, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.684068+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91403, 91401, NULL, 'merchant', 'menu.payment.merchant.appWorkbench', NULL, true, false, NULL, NULL, NULL, 4, false, false, 0, NULL, 0, false, 'subpage_group', NULL, NULL, NULL, NULL, NULL, '2026-07-23 09:32:12.692738+00', '2026-07-23 09:32:12.692738+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91404, 91403, 'merchant:app:route', 'merchant', 'menu.payment.merchant.payRoute', 'lucide:git-branch', true, false, '/payment/route/PayRouteConfig', '/mch/route', NULL, 1, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.695589+00', '2026-07-23 09:32:12.695589+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91405, 91403, 'merchant:gateway-pay-config', 'merchant', 'menu.payment.merchant.gatewayPayConfig', 'lucide:qr-code', true, false, '/payment/merchant/gateway-config/GatewayPayConfig', '/mch/gateway-config', NULL, 2, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, '', '', '2026-07-30 12:24:51.676811+00', '2026-07-30 12:24:51.676811+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91407, 91403, 'merchant:gateway-cashier', 'merchant', 'menu.payment.merchant.cashierConfig', 'lucide:monitor-smartphone', true, false, '/payment/merchant/cashier/CashierConfig', '/mch/cashier', NULL, 4, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.704415+00', '2026-07-23 09:32:12.704415+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91409, 91403, 'merchant:easypay', 'merchant', 'menu.payment.merchant.easypay', 'lucide:plug', true, false, '/payment/merchant/easypay/EasyPayConfig', '/mch/easypay', NULL, 6, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.710238+00', '2026-07-23 09:32:12.710238+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91411, 91402, 'channel:merchant:detail', 'merchant', 'menu.payment.merchant.channelMerchant.detail', NULL, true, false, '/payment/channel-merchant/detail/ChannelMerchantDetailDispatch', '/mch/channel-merchant/detail', NULL, 2, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, '', '', '2026-07-23 09:32:12.689613+00', '2026-07-23 09:32:12.689613+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91412, 91417, 'payment:wx:mch-app', 'merchant', 'menu.payment.wx.mchApp', 'lucide:message-circle', false, false, '/payment/wx/mch/MchWxAppList', '/mch/wx-app', NULL, 2, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-24 01:58:27.304104+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91413, 91403, 'merchant:app:workbench', 'merchant', 'menu.payment.merchant.appWorkbench', NULL, true, false, '/payment/merchant/app/MchAppWorkbench', '/mch/app/manage', NULL, 0, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-24 10:20:36.109679+00', '2026-07-24 13:08:44.946319+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91415, 91402, 'merchant:alipay-isv-auth', 'merchant', 'menu.payment.merchant.channelMerchant.detail', NULL, true, false, NULL, NULL, NULL, 3, false, false, 0, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-08-27 09:30:00+00', '2026-08-27 09:30:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91416, 91300, NULL, 'merchant', 'menu.mch.group.basic', 'lucide:boxes', false, false, NULL, '/mch-center/basic', '/mch/info', 1, true, false, 0, 1, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-30 16:00:00+00', '2026-09-01 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91417, 91300, NULL, 'merchant', 'menu.mch.group.pay', 'lucide:credit-card', false, false, NULL, '/mch-center/pay-config', '/mch/app', 2, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-08-30 16:00:00+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91420, 91417, 'payment:douyin:mch-app', 'merchant', 'menu.payment.douyin.mchApp', 'lucide:music-2', false, false, '/payment/douyin/mch/MchDyAppList', '/mch/douyin-app', NULL, 3, false, false, 0, 1, 2, false, 'menu', NULL, NULL, NULL, '', '', '2026-07-28 14:00:00+00', '2026-11-08 11:47:09.224912+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91421, 91402, 'channel:app', 'merchant', 'menu.payment.merchant.channelMerchant.alipayApp', NULL, true, false, '/payment/channel/alipay/manage/mch/app/AlipayMchAppManage', '/mch/channel-merchant/alipay-app-manage', NULL, 4, false, false, 0, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-25 01:53:14.928869+00', '2026-07-25 01:53:14.928869+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91422, 91300, NULL, 'merchant', 'menu.mch.group.biz', 'lucide:plug', false, false, NULL, '/mch-center/biz-config', '/mch/credential', 3, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-09-01 12:00:00+00', '2026-09-01 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91431, 91300, 'merchant:file', 'merchant', 'menu.payment.merchant.file', NULL, true, false, NULL, '/mch/file', NULL, 98, false, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-10-19 12:00:00+00', '2026-10-19 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91432, NULL, 'device', 'merchant', 'menu.device', 'lucide:hard-drive', false, false, NULL, '/mch/device', '/mch/device/qrcode', 5, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-06 00:00:00+00', '2026-11-06 14:22:50.567803+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91501, 91422, 'merchant:credential', 'merchant', 'menu.payment.merchant.credential', 'lucide:key', false, false, '/payment/merchant/credential/MerchantCredentialConfig', '/mch/credential', NULL, 1, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-24 13:08:44.950986+00', '2026-09-01 12:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91600, NULL, NULL, 'merchant', 'menu.develop', 'lucide:wrench', false, false, NULL, '/develop', '/develop/trade', 9, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-25 15:10:00+00', '2026-07-25 15:10:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91601, 91600, 'develop:trade', 'merchant', 'menu.develop.trade', 'lucide:credit-card', false, false, '/payment/develop/trade/DevelopTrade', '/develop/trade', NULL, 1, false, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-25 15:10:00+00', '2026-07-25 15:10:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91602, 91600, 'develop:gateway', 'merchant', 'menu.develop.gateway', 'lucide:globe', false, false, '/payment/develop/gateway/DevelopGateway', '/develop/gateway', NULL, 2, false, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-25 15:10:00+00', '2026-07-25 15:10:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91603, 91600, 'develop:sign', 'merchant', 'menu.develop.sign', 'lucide:pen-tool', false, false, '/payment/develop/sign/DevelopSign', '/develop/sign', NULL, 4, false, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-25 15:10:00+00', '2026-07-25 15:10:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91604, 91600, 'develop:auth', 'merchant', 'menu.develop.auth', 'lucide:shield-check', false, false, '/payment/develop/auth/ChannelAuth', '/develop/auth', NULL, 3, false, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-25 15:10:00+00', '2026-07-25 15:10:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91700, NULL, 'plugin', 'merchant', 'menu.plugin', 'lucide:puzzle', false, false, NULL, '/plugin', '/plugin/easypay/order', 10, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91701, 91700, NULL, 'merchant', 'menu.plugin.easypay', 'lucide:plug', false, false, NULL, '/plugin/easypay', '/plugin/easypay/order', 1, true, false, 0, NULL, 0, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91702, 91701, 'plugin:easypay-order', 'merchant', 'menu.plugin.easypay.order', 'lucide:credit-card', false, false, '/plugin/easypay/EasyPayOrderList', '/plugin/easypay/order', NULL, 1, true, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91703, 91701, 'plugin:easypay-refund', 'merchant', 'menu.plugin.easypay.refund', 'lucide:undo-2', false, false, '/plugin/easypay/EasyPayRefundOrderList', '/plugin/easypay/refund-order', NULL, 2, true, false, 0, NULL, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-26 02:00:00+00', '2026-07-26 02:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91800, 91810, NULL, 'merchant', 'menu.log', 'lucide:file-text', false, false, NULL, '/log', '/log/login', 1, false, false, 0, 1, 2, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-09 00:00:00+00', '2026-11-09 06:55:43.455768+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91801, 91800, 'merchant:log:login', 'merchant', 'menu.log.login', 'lucide:log-in', false, false, '/system/log/login/LoginLogList', '/log/login', NULL, 1, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-09 00:00:00+00', '2026-11-09 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91802, 91800, 'merchant:log:operate', 'merchant', 'menu.log.operate', 'lucide:activity', false, false, '/system/log/operate/OperateLogList', '/log/operate', NULL, 2, false, false, 0, 1, 1, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-11-09 00:00:00+00', '2026-11-09 00:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (91810, NULL, NULL, 'merchant', 'menu.system', 'lucide:sliders-horizontal', false, false, NULL, '/system', '/log', 0, true, false, 0, 1, 1, false, 'catalog', NULL, NULL, NULL, NULL, NULL, '2026-11-09 00:00:00+00', '2026-11-09 09:03:32.154262+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (900001, 304, 'iam:social', 'admin', 'menu.system.config.thirdPlatform', 'lucide:share-2', false, false, '/system/config/third-platform/ThirdPlatform', '/system/config/third-platform', NULL, 5, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, NULL, '2026-07-13 02:15:41.505142+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (3040101, 304, 'system:security-config', 'admin', 'menu.system.security.system', 'lucide:lock', false, false, '/system/config/security/SystemSecurityConfig', '/system/config/security/system', NULL, 2, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-07-16 07:31:19.446929+00', '2026-08-27 09:32:24.889475+00', true);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (3040201, 30402, 'system:oss-config', 'admin', 'menu.system.config.platform', NULL, true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-08-27 09:30:00+00', '2026-08-27 09:30:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (3040202, 30402, 'system:ai-config', 'admin', 'menu.system.config.platform', NULL, true, false, NULL, NULL, NULL, 2, false, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-11-19 08:30:18.102652+00', '2026-11-19 08:30:18.102652+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040101, 4040130, 'merchant:workbench', 'admin', 'menu.payment.merchant.workbench', '', true, false, '/payment/merchant/manage/workbench/MerchantManage', '/payment/merchant/manage', NULL, 2, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-04-13 16:00:00+00', '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040102, 4040130, 'merchant:credential', 'admin', 'menu.payment.merchant.credential', NULL, true, false, '/payment/merchant/manage/credential/MerchantCredentialConfig', '/payment/merchant/manage/credential', NULL, 3, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-01 16:00:00+00', '2026-07-13 10:13:20.809377+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040103, 4040130, 'merchant:profile', 'admin', 'menu.payment.merchant.profile', NULL, true, false, '/payment/merchant/manage/info/MchInfoManage', '/payment/merchant/manage/info', NULL, 1, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040106, 4040131, 'channel:merchant', 'admin', 'menu.payment.merchant.channelMerchant', NULL, true, false, '/payment/global/channel-merchant/ChannelMerchantList', '/payment/global/channel-merchant', NULL, 6, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-03 16:00:00+00', '2026-07-22 13:50:46.61698+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040108, 4040130, 'merchant:user', 'admin', 'menu.payment.merchant.user', '', true, false, '/payment/merchant/user/MerchantUserList', '/payment/merchant/user', NULL, 8, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-04 16:00:00+00', '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040109, 4040131, 'channel:merchant:create', 'admin', 'menu.payment.merchant.channelMerchant.create', NULL, true, false, '/payment/global/channel-merchant/ChannelMerchantCreate', '/payment/global/channel-merchant/create', NULL, 9, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-05 16:00:00+00', '2026-07-22 13:50:46.619325+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040110, 4040130, 'merchant:app', 'admin', 'menu.payment.merchant.app', NULL, true, false, '/payment/merchant/app/MchAppInfoList', '/payment/merchant/app', NULL, 10, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-24 16:00:00+00', '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040111, 4040130, 'merchant:app:route', 'admin', 'menu.payment.merchant.payRoute', NULL, true, false, '/payment/route/PayRouteConfig', '/payment/route', NULL, 2, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-05-24 22:23:46.483985+00', '2026-07-22 13:50:46.613056+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040112, 4040131, 'channel:merchant:detail', 'admin', 'menu.payment.merchant.channelMerchant.detail', NULL, true, false, '/payment/global/channel-merchant/detail/ChannelMerchantDetailDispatch', '/payment/global/channel-merchant/detail', NULL, 10, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-06-07 19:48:34.936565+00', '2026-07-22 13:50:46.623111+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040114, 4040132, 'channel:app', 'admin', 'menu.payment.merchant.channelMerchant.alipayApp', NULL, true, false, '/payment/channel/alipay/manage/mch/app/AlipayMchAppManage', '/payment/global/channel-merchant/alipay-app-manage', NULL, 12, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-06-11 22:28:11.274785+00', '2026-07-22 13:50:46.635605+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040116, 401, 'payment:platform:provider', 'admin', 'menu.payment.platform.provider.manage', 'lucide:wallet', false, false, '/payment/masterdata/provider/PayProviderList', '/payment/platform/pay-provider', NULL, 0.5, true, false, 1, 1, 0, false, 'menu', NULL, NULL, NULL, NULL, NULL, '2026-06-17 10:00:31.640482+00', '2026-06-27 13:01:24.318649+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040117, 4040130, 'merchant:store', 'admin', 'menu.payment.merchant.store', NULL, true, false, '/payment/merchant/store/MchStoreInfoList', '/payment/merchant/store', NULL, 15, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-06-24 16:00:00+00', '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040120, 4040130, 'merchant:wx-verify', 'admin', 'menu.payment.merchant.wxVerify', NULL, true, false, '/payment/merchant/manage/wx-verify/MchWxDomainVerifyList', '/payment/merchant/manage/wx-verify', NULL, 20, true, false, 1, 1, 0, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-09 16:00:00+00', '2026-07-11 03:37:15.424776+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040121, 4040130, 'merchant:gateway-pay-config', 'admin', 'menu.payment.merchant.gatewayPayConfig', NULL, true, false, '/payment/merchant/gateway-config/GatewayPayConfig', '/payment/merchant/gateway-config', NULL, 3, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-30 12:24:51.675237+00', '2026-07-30 12:24:51.675237+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040122, 4040130, 'merchant:gateway-cashier', 'admin', 'menu.payment.merchant.cashierConfig', NULL, true, false, '/payment/merchant/cashier/CashierConfig', '/payment/merchant/cashier', NULL, 5, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:00:13.374496+00', '2026-07-15 09:03:23.614722+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040123, 4040130, 'merchant:app:workbench', 'admin', 'menu.payment.merchant.appWorkbench', NULL, true, false, '/payment/merchant/app/MchAppWorkbench', '/payment/merchant/app/manage', NULL, 11, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-11 08:00:00+00', '2026-07-11 08:00:00+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040124, 4040130, 'merchant:easypay', 'admin', 'menu.payment.merchant.easypay', NULL, true, false, '/payment/merchant/easypay/EasyPayConfig', '/payment/merchant/easypay', NULL, 6, true, false, 1, 1, 1, false, 'subpage', NULL, NULL, NULL, NULL, NULL, '2026-07-15 00:00:00+00', '2026-07-15 09:03:23.618+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040130, 40401, NULL, 'admin', 'menu.payment.merchant.group.manage', 'lucide:settings-2', true, false, NULL, NULL, NULL, 1, false, false, 1, 1, 0, false, 'subpage_group', NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:37:15.421585+00', '2026-07-11 03:37:15.421585+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040131, 40401, NULL, 'admin', 'menu.payment.merchant.group.channelMerchant', 'lucide:repeat', true, false, NULL, NULL, NULL, 2, false, false, 1, 1, 0, false, 'subpage_group', NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:37:15.421585+00', '2026-07-11 03:37:15.421585+00', false);
INSERT INTO public.iam_perm_menu (id, pid, menu_code, client_code, i18n_key, icon, hidden, hide_children_menu, component, path, redirect, sort_no, keep_alive, affix_tab, creator, last_modifier, version, deleted, menu_type, badge, badge_type, badge_variants, iframe_src, link, create_time, last_modified_time, query_sync) VALUES (4040132, 40401, NULL, 'admin', 'menu.payment.merchant.group.channelApp', 'lucide:layout-grid', true, false, NULL, NULL, NULL, 3, false, false, 1, 1, 0, false, 'subpage_group', NULL, NULL, NULL, NULL, NULL, '2026-07-11 03:37:15.421585+00', '2026-07-13 10:13:20.804554+00', false);

-- ----------------------------
-- 内置角色菜单绑定（全量；纯净种子不承担角色绑定）
-- ----------------------------
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000001, 1, 1);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000003, 1, 3);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000004, 1, 4);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000006, 1, 6);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521623474176, 1, 7);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000008, 1, 8);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000101, 1, 101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000102, 1, 102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000301, 1, 301);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000302, 1, 302);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000304, 1, 304);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000305, 1, 305);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000307, 1, 307);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000308, 1, 308);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000309, 1, 309);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000310, 1, 310);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521598308353, 1, 311);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000312, 1, 312);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000313, 1, 313);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000401, 1, 401);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000404, 1, 404);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696961, 1, 405);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696962, 1, 406);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521602502660, 1, 409);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000601, 1, 601);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000602, 1, 602);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000603, 1, 603);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (9200000000000000001, 1, 604);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521619279873, 1, 605);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521619279874, 1, 606);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521619279872, 1, 607);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000608, 1, 608);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521610891267, 1, 610);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521610891268, 1, 611);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000612, 1, 612);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000613, 1, 613);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000618, 1, 618);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000619, 1, 619);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000640, 1, 640);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000650, 1, 650);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000651, 1, 651);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000653, 1, 653);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000654, 1, 654);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000655, 1, 655);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000656, 1, 656);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000657, 1, 657);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000658, 1, 658);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000659, 1, 659);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000660, 1, 660);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000661, 1, 661);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000662, 1, 662);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000663, 1, 663);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000664, 1, 664);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000665, 1, 665);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521623474177, 1, 701);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040135, 1, 702);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000801, 1, 801);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000802, 1, 802);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000803, 1, 803);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521619279875, 1, 804);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000901, 1, 901);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521610891265, 1, 905);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000914, 1, 914);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000917, 1, 917);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000000920, 1, 920);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030101, 1, 30101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030103, 1, 30103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030201, 1, 30201);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030202, 1, 30202);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521602502659, 1, 30203);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030402, 1, 30402);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030403, 1, 30403);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030501, 1, 30501);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030601, 1, 30601);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000030701, 1, 30701);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2096121917350000101, 1, 30702);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521602502656, 1, 31101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521602502657, 1, 31102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040101, 1, 40101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040102, 1, 40102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040103, 1, 40103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040104, 1, 40104);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040105, 1, 40105);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (401060000001, 1, 40106);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (401060000002, 1, 40107);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521602502661, 1, 40108);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696960, 1, 40109);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040401, 1, 40401);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040402, 1, 40402);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040501, 1, 40501);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040502, 1, 40502);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040504, 1, 40504);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040505, 1, 40505);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040506, 1, 40506);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040507, 1, 40507);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040508, 1, 40508);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2079866296000000691, 1, 40583);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040584, 1, 40584);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696963, 1, 40601);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696964, 1, 40602);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040603, 1, 40603);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000040604, 1, 40604);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085571, 1, 61101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085572, 1, 61102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085573, 1, 61103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085569, 1, 61104);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085568, 1, 61105);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521615085570, 1, 61106);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521623474178, 1, 70101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521623474179, 1, 70102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000900001, 1, 900001);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521598308352, 1, 3040101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521594114048, 1, 3040201);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040134, 1, 3040202);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040101, 1, 4040101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040102, 1, 4040102);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040103, 1, 4040103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040106, 1, 4040106);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040108, 1, 4040108);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040109, 1, 4040109);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040110, 1, 4040110);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040111, 1, 4040111);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040112, 1, 4040112);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040114, 1, 4040114);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040116, 1, 4040116);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040117, 1, 4040117);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040120, 1, 4040120);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040121, 1, 4040121);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040122, 1, 4040122);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040123, 1, 4040123);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098335521606696965, 1, 4040124);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040130, 1, 4040130);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040131, 1, 4040131);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000004040132, 1, 4040132);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784773822002001, 2, 91001);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784773822003002, 2, 91002);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784773822003003, 2, 91003);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2026112300000000001, 2, 91004);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784778494911003, 2, 91100);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784778494911004, 2, 91101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1784778494911002, 2, 91103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2083360959848714240, 2, 91110);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2083360959857102848, 2, 91111);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2083360959857102849, 2, 91112);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091120, 2, 91120);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091121, 2, 91121);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091122, 2, 91122);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091123, 2, 91123);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091124, 2, 91124);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091125, 2, 91125);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091126, 2, 91126);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091127, 2, 91127);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091128, 2, 91128);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091129, 2, 91129);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091130, 2, 91130);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091170, 2, 91170);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091171, 2, 91171);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091173, 2, 91173);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091180, 2, 91180);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091181, 2, 91181);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091182, 2, 91182);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091183, 2, 91183);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091184, 2, 91184);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091185, 2, 91185);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091186, 2, 91186);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091187, 2, 91187);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091188, 2, 91188);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091189, 2, 91189);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091190, 2, 91190);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000091191, 2, 91191);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149880750080, 2, 91200);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149889138688, 2, 91201);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149893332992, 2, 91202);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091203, 2, 91203);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091204, 2, 91204);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527296, 2, 91300);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527297, 2, 91301);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527298, 2, 91302);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527299, 2, 91303);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527300, 2, 91304);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080662589891878912, 2, 91305);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091306, 2, 91306);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091308, 2, 91308);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091310, 2, 91310);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149897527302, 2, 91401);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149901721600, 2, 91402);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149901721603, 2, 91403);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149901721604, 2, 91404);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149905915904, 2, 91405);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149905915906, 2, 91407);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149910110208, 2, 91409);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080584149901721602, 2, 91411);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (920000000001, 2, 91412);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080600725350727680, 2, 91413);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2092949683508047872, 2, 91415);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098298729809514496, 2, 91416);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098298729817903104, 2, 91417);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2083360959840325632, 2, 91420);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080835059550670848, 2, 91421);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2098298729817903105, 2, 91422);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2077568468000030001, 2, 91431);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091432, 2, 91432);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080641499102658560, 2, 91501);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080921659299221504, 2, 91600);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080921659303415808, 2, 91601);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080921659303415809, 2, 91602);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080921659311804416, 2, 91603);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2080921659311804417, 2, 91604);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2081221795145486336, 2, 91700);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2081221795359395840, 2, 91701);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2081221795363590144, 2, 91702);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2081221795363590145, 2, 91703);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091800, 2, 91800);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091801, 2, 91801);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091802, 2, 91802);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (1000000091810, 2, 91810);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091001, 3, 91001);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091002, 3, 91002);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091003, 3, 91003);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2026112300000000002, 3, 91004);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091100, 3, 91100);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091101, 3, 91101);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091103, 3, 91103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091110, 3, 91110);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091111, 3, 91111);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091112, 3, 91112);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091127, 3, 91127);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091128, 3, 91128);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091129, 3, 91129);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091130, 3, 91130);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091200, 3, 91200);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091201, 3, 91201);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091202, 3, 91202);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091203, 3, 91203);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (3000091310, 3, 91310);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2084000000000000001, 6, 91100);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2084000000000000002, 6, 91103);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2084000000000000003, 6, 91110);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2084000000000000004, 6, 91111);
INSERT INTO public.iam_role_menu (id, role_id, menu_id) VALUES (2084000000000000005, 6, 91112);

