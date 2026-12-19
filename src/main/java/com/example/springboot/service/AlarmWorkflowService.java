package com.example.springboot.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AlarmWorkflowService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @PostConstruct
    public void init() {
        createTables();
        seedIfEmpty();
    }

    public void createTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS sensor_mapping (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "sensor_id VARCHAR(100) NOT NULL UNIQUE," +
                "bas_point_name VARCHAR(150)," +
                "component_guid VARCHAR(150)," +
                "equipment_name VARCHAR(150)," +
                "system_id VARCHAR(100)," +
                "floor VARCHAR(50)," +
                "room VARCHAR(100)," +
                "zone VARCHAR(100)," +
                "monitored_variable VARCHAR(100)," +
                "unit VARCHAR(30)," +
                "threshold_high DECIMAL(12,3)," +
                "threshold_low DECIMAL(12,3)," +
                "access_type VARCHAR(50)," +
                "component_category VARCHAR(100)," +
                "model_id VARCHAR(100)," +
                "element_id INT," +
                "ifc_guid VARCHAR(150)," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        addColumnIfMissing("sensor_mapping", "model_id", "VARCHAR(100)");
        addColumnIfMissing("sensor_mapping", "element_id", "INT");
        addColumnIfMissing("sensor_mapping", "ifc_guid", "VARCHAR(150)");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS raw_alarm (" +
                "alarm_id VARCHAR(100) PRIMARY KEY," +
                "sensor_id VARCHAR(100) NOT NULL," +
                "alarm_time DATETIME NOT NULL," +
                "current_value DECIMAL(12,3)," +
                "threshold_value DECIMAL(12,3)," +
                "severity VARCHAR(30)," +
                "alarm_type VARCHAR(80)," +
                "status VARCHAR(30) DEFAULT 'new'," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "INDEX idx_raw_sensor_time(sensor_id, alarm_time)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS raw_data_record (" +
                "record_id VARCHAR(100) PRIMARY KEY," +
                "source_type VARCHAR(60)," +
                "acquisition_mode VARCHAR(60)," +
                "trigger_origin VARCHAR(60)," +
                "record_type VARCHAR(80)," +
                "related_point_id VARCHAR(120)," +
                "location_hint VARCHAR(150)," +
                "recorded_at DATETIME," +
                "record_summary TEXT," +
                "payload_json TEXT," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "INDEX idx_record_point(related_point_id)," +
                "INDEX idx_record_time(recorded_at)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS evidence_object (" +
                "evidence_id VARCHAR(100) PRIMARY KEY," +
                "grouping_key VARCHAR(100)," +
                "source_type VARCHAR(60)," +
                "acquisition_mode VARCHAR(60)," +
                "trigger_origin VARCHAR(60)," +
                "evidence_type VARCHAR(80)," +
                "severity VARCHAR(30)," +
                "recorded_at DATETIME," +
                "numeric_value DECIMAL(12,3)," +
                "threshold_value DECIMAL(12,3)," +
                "deviation_value DECIMAL(12,3)," +
                "unit VARCHAR(30)," +
                "confidence DECIMAL(8,3)," +
                "location_hint VARCHAR(150)," +
                "related_point_id VARCHAR(120)," +
                "component_guid VARCHAR(150)," +
                "component_name VARCHAR(150)," +
                "zone_name VARCHAR(100)," +
                "system_name VARCHAR(100)," +
                "floor VARCHAR(50)," +
                "room VARCHAR(100)," +
                "partition_name VARCHAR(100)," +
                "localization_level VARCHAR(60)," +
                "target_granularity VARCHAR(60)," +
                "candidate_targets_json TEXT," +
                "raw_record_ids_json TEXT," +
                "evidence_summary TEXT," +
                "trigger_condition TEXT," +
                "recommended_action TEXT," +
                "interpretation_json TEXT," +
                "grounding_json TEXT," +
                "trend_json TEXT," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "INDEX idx_evidence_group(grouping_key)," +
                "INDEX idx_evidence_component(component_guid)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS grouped_issue (" +
                "issue_group_id VARCHAR(100) PRIMARY KEY," +
                "component_guid VARCHAR(150)," +
                "system_id VARCHAR(100)," +
                "related_sensor_ids TEXT," +
                "raw_alarm_count INT DEFAULT 0," +
                "suppressed_count INT DEFAULT 0," +
                "highest_severity VARCHAR(30)," +
                "start_time DATETIME," +
                "end_time DATETIME," +
                "duration INT DEFAULT 0," +
                "status VARCHAR(40) DEFAULT 'new'," +
                "suspected_component VARCHAR(150)," +
                "affected_components TEXT," +
                "model_status VARCHAR(40) DEFAULT 'not_located'," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "INDEX idx_issue_component(component_guid)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        addColumnIfMissing("grouped_issue", "source_type", "VARCHAR(60)");
        addColumnIfMissing("grouped_issue", "acquisition_mode", "VARCHAR(60)");
        addColumnIfMissing("grouped_issue", "trigger_origin", "VARCHAR(60)");
        addColumnIfMissing("grouped_issue", "evidence_type", "VARCHAR(80)");
        addColumnIfMissing("grouped_issue", "issue_title", "VARCHAR(200)");
        addColumnIfMissing("grouped_issue", "location_hint", "VARCHAR(150)");
        addColumnIfMissing("grouped_issue", "localization_level", "VARCHAR(60)");
        addColumnIfMissing("grouped_issue", "target_granularity", "VARCHAR(60)");
        addColumnIfMissing("grouped_issue", "primary_target_name", "VARCHAR(150)");
        addColumnIfMissing("grouped_issue", "candidate_components_json", "TEXT");
        addColumnIfMissing("grouped_issue", "target_zone", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "target_system", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "target_summary", "TEXT");
        addColumnIfMissing("grouped_issue", "record_ids_json", "TEXT");
        addColumnIfMissing("grouped_issue", "evidence_ids_json", "TEXT");
        addColumnIfMissing("grouped_issue", "evidence_count", "INT DEFAULT 0");
        addColumnIfMissing("grouped_issue", "raw_data_record_count", "INT DEFAULT 0");
        addColumnIfMissing("grouped_issue", "evidence_summary", "TEXT");
        addColumnIfMissing("grouped_issue", "description", "TEXT");
        addColumnIfMissing("grouped_issue", "trigger_condition", "TEXT");
        addColumnIfMissing("grouped_issue", "recommended_action", "TEXT");
        addColumnIfMissing("grouped_issue", "current_value", "DECIMAL(12,3)");
        addColumnIfMissing("grouped_issue", "threshold_value", "DECIMAL(12,3)");
        addColumnIfMissing("grouped_issue", "exceedance", "DECIMAL(12,3)");
        addColumnIfMissing("grouped_issue", "exceedance_ratio", "DECIMAL(8,3)");
        addColumnIfMissing("grouped_issue", "unit", "VARCHAR(30)");
        addColumnIfMissing("grouped_issue", "sensor_id", "VARCHAR(120)");
        addColumnIfMissing("grouped_issue", "bas_point_name", "VARCHAR(150)");
        addColumnIfMissing("grouped_issue", "floor", "VARCHAR(50)");
        addColumnIfMissing("grouped_issue", "room", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "zone_name", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "partition_name", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "model_id", "VARCHAR(100)");
        addColumnIfMissing("grouped_issue", "element_id", "INT");
        addColumnIfMissing("grouped_issue", "ifc_guid", "VARCHAR(150)");
        addColumnIfMissing("grouped_issue", "grouping_rules_json", "TEXT");
        addColumnIfMissing("grouped_issue", "trend_json", "TEXT");
        addColumnIfMissing("grouped_issue", "grounding_json", "TEXT");
        addColumnIfMissing("grouped_issue", "confidence", "DECIMAL(8,3)");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS action_recommendation (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "issue_group_id VARCHAR(100) NOT NULL UNIQUE," +
                "priority_score VARCHAR(30)," +
                "verification_mode VARCHAR(50)," +
                "dispatch_readiness VARCHAR(40)," +
                "required_preparation VARCHAR(120)," +
                "recommended_next_action VARCHAR(300)," +
                "expert_decision VARCHAR(80)," +
                "expert_note TEXT," +
                "current_value DECIMAL(12,3)," +
                "threshold_value DECIMAL(12,3)," +
                "exceedance DECIMAL(12,3)," +
                "exceedance_ratio DECIMAL(8,3)," +
                "trigger_condition VARCHAR(300)," +
                "evidence_summary TEXT," +
                "initial_risk_level VARCHAR(40)," +
                "rule_trace TEXT," +
                "historical_feedback TEXT," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS action_package (" +
                "package_id VARCHAR(100) PRIMARY KEY," +
                "issue_group_id VARCHAR(100) NOT NULL," +
                "component_guid VARCHAR(150)," +
                "sensor_id VARCHAR(100)," +
                "alarm_summary TEXT," +
                "floor VARCHAR(50)," +
                "room VARCHAR(100)," +
                "zone VARCHAR(100)," +
                "priority_score VARCHAR(30)," +
                "dispatch_readiness VARCHAR(40)," +
                "required_preparation VARCHAR(120)," +
                "checklist TEXT," +
                "feedback_template TEXT," +
                "reference_snapshot_url TEXT," +
                "feasibility_status VARCHAR(40)," +
                "feasibility_note TEXT," +
                "status VARCHAR(40) DEFAULT 'generated'," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "INDEX idx_pkg_issue(issue_group_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        addColumnIfMissing("action_package", "package_type", "VARCHAR(60)");
        addColumnIfMissing("action_package", "target_granularity", "VARCHAR(60)");
        addColumnIfMissing("action_package", "target_summary", "TEXT");
        addColumnIfMissing("action_package", "candidate_components_json", "TEXT");
        addColumnIfMissing("action_package", "evidence_source", "VARCHAR(60)");
        addColumnIfMissing("action_package", "acquisition_mode", "VARCHAR(60)");
        addColumnIfMissing("action_package", "trigger_origin", "VARCHAR(60)");
        addColumnIfMissing("action_package", "evidence_summary", "TEXT");
        addColumnIfMissing("action_package", "expert_note", "TEXT");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS field_feedback (" +
                "feedback_id VARCHAR(100) PRIMARY KEY," +
                "package_id VARCHAR(100) NOT NULL," +
                "verification_result VARCHAR(50)," +
                "action_required VARCHAR(50)," +
                "actual_difficulty VARCHAR(50)," +
                "preparation_used VARCHAR(120)," +
                "note TEXT," +
                "photo_url TEXT," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "INDEX idx_feedback_pkg(package_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS rule_feedback_stats (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "component_guid VARCHAR(150)," +
                "component_category VARCHAR(100)," +
                "sensor_id VARCHAR(100)," +
                "false_alarm_count INT DEFAULT 0," +
                "access_difficulty_count INT DEFAULT 0," +
                "model_update_required_count INT DEFAULT 0," +
                "inconsistent_count INT DEFAULT 0," +
                "last_updated DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "UNIQUE KEY uk_rule_stats(component_guid, sensor_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        addColumnIfMissing("rule_feedback_stats", "sensor_fault_count", "INT DEFAULT 0");
        addColumnIfMissing("rule_feedback_stats", "environmental_effect_count", "INT DEFAULT 0");
        addColumnIfMissing("rule_feedback_stats", "confirmed_damage_count", "INT DEFAULT 0");
        addColumnIfMissing("rule_feedback_stats", "evidence_type", "VARCHAR(80)");
    }

    private void addColumnIfMissing(String tableName, String columnName, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class,
                tableName,
                columnName);
        if (count == null || count == 0) {
            jdbcTemplate.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + ddl);
        }
    }

    private void seedIfEmpty() {
        Integer evidenceCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM evidence_object", Integer.class);
        Integer issueCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM grouped_issue", Integer.class);
        if (evidenceCount == null || evidenceCount == 0) {
            replayMockAlarms();
            return;
        }
        if (issueCount == null || issueCount == 0) {
            groupRawAlarms();
        }
    }

    public Map<String, Object> replayMockAlarms() {
        jdbcTemplate.update("DELETE FROM field_feedback");
        jdbcTemplate.update("DELETE FROM action_package");
        jdbcTemplate.update("DELETE FROM action_recommendation");
        jdbcTemplate.update("DELETE FROM grouped_issue");
        jdbcTemplate.update("DELETE FROM evidence_object");
        jdbcTemplate.update("DELETE FROM raw_data_record");
        jdbcTemplate.update("DELETE FROM raw_alarm");
        jdbcTemplate.update("DELETE FROM rule_feedback_stats");
        seedSensorMappings();
        seedRawRecordsAndEvidence();
        groupRawAlarms();
        return dashboard();
    }

    private void seedSensorMappings() {
        List<Object[]> rows = Arrays.asList(
                new Object[]{
                        "STRESS_B18", "BMS.STR.F3.A.B18.STRESS",
                        "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", "主梁 B-18",
                        "STRUCTURE", "F3", "A-301", "F3-A 结构分区",
                        "stress", "MPa", 280, null, "room", "beam", "default", 6488202, "271aByp6H8SvKwpgVoiQvb"
                },
                new Object[]{
                        "ZONE_VIB_F3A", "SHM.F3.A.GLOBAL.VIBRATION",
                        "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", "F3-A 结构分区",
                        "STRUCTURE", "F3", "A-301", "F3-A 结构分区",
                        "global_vibration", "mm/s", 4.8, null, "room", "zone", "default", 6488202, "271aByp6H8SvKwpgVoiQvb"
                },
                new Object[]{
                        "NDT_B18_FOLLOWUP", "NDT.B18.UT.FOLLOWUP",
                        "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", "主梁 B-18",
                        "STRUCTURE", "F3", "A-301", "F3-A 结构分区",
                        "ndt_damage_index", "grade", 2.0, null, "room", "beam", "default", 6488202, "271aByp6H8SvKwpgVoiQvb"
                }
        );
        for (Object[] row : rows) {
            jdbcTemplate.update("INSERT INTO sensor_mapping(sensor_id, bas_point_name, component_guid, equipment_name, system_id, floor, room, zone, monitored_variable, unit, threshold_high, threshold_low, access_type, component_category, model_id, element_id, ifc_guid) " +
                            "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) " +
                            "ON DUPLICATE KEY UPDATE bas_point_name=VALUES(bas_point_name), component_guid=VALUES(component_guid), equipment_name=VALUES(equipment_name), system_id=VALUES(system_id), floor=VALUES(floor), room=VALUES(room), zone=VALUES(zone), monitored_variable=VALUES(monitored_variable), unit=VALUES(unit), threshold_high=VALUES(threshold_high), threshold_low=VALUES(threshold_low), access_type=VALUES(access_type), component_category=VALUES(component_category), model_id=VALUES(model_id), element_id=VALUES(element_id), ifc_guid=VALUES(ifc_guid)",
                    row);
        }
    }

    private void seedRawRecordsAndEvidence() {
        seedContinuousMonitoringCase();
        seedZoneAnomalyCase();
        seedTriggeredNdtCase();
    }

    private void seedContinuousMonitoringCase() {
        LocalDateTime base = LocalDateTime.of(2026, 4, 25, 10, 18, 0);
        List<String> recordIds = new ArrayList<String>();
        List<Map<String, Object>> series = new ArrayList<Map<String, Object>>();
        double[] values = new double[]{288.2, 296.8, 301.6, 307.9, 312.5};
        for (int i = 0; i < values.length; i++) {
            String alarmId = "RAW-B18-" + String.format("%02d", i + 1);
            String recordId = "RDR-B18-" + String.format("%02d", i + 1);
            LocalDateTime pointTime = base.plusMinutes(i * 2L);
            recordIds.add(recordId);
            jdbcTemplate.update("INSERT INTO raw_alarm(alarm_id, sensor_id, alarm_time, current_value, threshold_value, severity, alarm_type, status) VALUES(?,?,?,?,?,?,?,?)",
                    alarmId,
                    "STRESS_B18",
                    Timestamp.valueOf(pointTime),
                    BigDecimal.valueOf(values[i]),
                    BigDecimal.valueOf(280),
                    "critical",
                    "stress_threshold_exceedance",
                    "new");
            Map<String, Object> payload = new LinkedHashMap<String, Object>();
            payload.put("value", values[i]);
            payload.put("unit", "MPa");
            payload.put("threshold", 280);
            payload.put("alarmId", alarmId);
            jdbcTemplate.update("INSERT INTO raw_data_record(record_id, source_type, acquisition_mode, trigger_origin, record_type, related_point_id, location_hint, recorded_at, record_summary, payload_json) VALUES(?,?,?,?,?,?,?,?,?,?)",
                    recordId,
                    "SHM",
                    "continuous_monitoring",
                    "SHM_alarm",
                    "timeseries_sample",
                    "STRESS_B18",
                    "F3-A 结构分区",
                    Timestamp.valueOf(pointTime),
                    "主梁 B-18 应力时序样本",
                    json(payload));
            Map<String, Object> point = new LinkedHashMap<String, Object>();
            point.put("time", pointTime.format(DateTimeFormatter.ofPattern("HH:mm")));
            point.put("value", values[i]);
            series.add(point);
        }

        Map<String, Object> interpretation = new LinkedHashMap<String, Object>();
        interpretation.put("currentValue", 312.5);
        interpretation.put("threshold", 280);
        interpretation.put("exceedance", 32.5);
        interpretation.put("exceedanceRatio", 0.116);
        interpretation.put("continuousMinutes", 8);
        interpretation.put("riskLevel", "high");
        interpretation.put("evidenceAbstract", "最近 8 分钟持续高于阈值，过去 30 分钟均值提升 12.4%，连续 3 次采样超限。");

        Map<String, Object> grounding = baseGrounding(
                "BMS.STR.F3.A.B18.STRESS",
                "STRESS_B18",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                6488202,
                "271aByp6H8SvKwpgVoiQvb",
                "default",
                "A-301",
                "F3-A 结构分区",
                0.96,
                "direct_component",
                "component");

        jdbcTemplate.update("INSERT INTO evidence_object(evidence_id, grouping_key, source_type, acquisition_mode, trigger_origin, evidence_type, severity, recorded_at, numeric_value, threshold_value, deviation_value, unit, confidence, location_hint, related_point_id, component_guid, component_name, zone_name, system_name, floor, room, partition_name, localization_level, target_granularity, candidate_targets_json, raw_record_ids_json, evidence_summary, trigger_condition, recommended_action, interpretation_json, grounding_json, trend_json) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                "EVI-B18-STRESS-001",
                "CASE-B18-CM",
                "SHM",
                "continuous_monitoring",
                "SHM_alarm",
                "stress_threshold_exceedance",
                "critical",
                Timestamp.valueOf(base.plusMinutes(8)),
                BigDecimal.valueOf(312.5),
                BigDecimal.valueOf(280),
                BigDecimal.valueOf(32.5),
                "MPa",
                BigDecimal.valueOf(0.96),
                "F3-A 结构分区",
                "STRESS_B18",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                "主梁 B-18",
                "F3-A 结构分区",
                "结构系统 / 主梁",
                "F3",
                "A-301",
                "F3-A 结构分区",
                "direct_component",
                "component",
                json(Collections.singletonList(candidate("主梁 B-18", "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", 0.96))),
                json(recordIds),
                "主梁 B-18 连续应力监测持续超限，已形成可直接复核的结构异常证据。",
                "应力 > 280 MPa 且持续超过 5 分钟。",
                "确认分诊结果并生成构件级行动包，要求现场复核梁端与跨中应力读数并拍照回传。",
                json(interpretation),
                json(grounding),
                json(series));
    }

    private void seedZoneAnomalyCase() {
        LocalDateTime base = LocalDateTime.of(2026, 4, 25, 14, 0, 0);
        List<String> recordIds = new ArrayList<String>();
        List<Map<String, Object>> series = new ArrayList<Map<String, Object>>();
        double[] values = new double[]{4.2, 4.7, 5.1, 5.4};
        for (int i = 0; i < values.length; i++) {
            String recordId = "RDR-F3A-VIB-" + String.format("%02d", i + 1);
            LocalDateTime pointTime = base.plusMinutes(i * 5L);
            recordIds.add(recordId);
            Map<String, Object> payload = new LinkedHashMap<String, Object>();
            payload.put("zone", "F3-A 结构分区");
            payload.put("value", values[i]);
            payload.put("unit", "mm/s");
            payload.put("candidates", Arrays.asList("主梁 B-12", "主梁 B-18", "支柱 P-03"));
            jdbcTemplate.update("INSERT INTO raw_data_record(record_id, source_type, acquisition_mode, trigger_origin, record_type, related_point_id, location_hint, recorded_at, record_summary, payload_json) VALUES(?,?,?,?,?,?,?,?,?,?)",
                    recordId,
                    "SHM",
                    "continuous_monitoring",
                    "SHM_alarm",
                    "aggregated_vibration_sample",
                    "ZONE_VIB_F3A",
                    "F3-A 结构分区",
                    Timestamp.valueOf(pointTime),
                    "F3-A 区域整体振动样本",
                    json(payload));
            Map<String, Object> point = new LinkedHashMap<String, Object>();
            point.put("time", pointTime.format(DateTimeFormatter.ofPattern("HH:mm")));
            point.put("value", values[i]);
            series.add(point);
        }

        List<Map<String, Object>> candidates = Arrays.asList(
                candidate("主梁 B-12", "BIM-GUID-STR-B12", 0.78),
                candidate("主梁 B-18", "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", 0.91),
                candidate("支柱 P-03", "BIM-GUID-COL-P03", 0.64)
        );

        Map<String, Object> interpretation = new LinkedHashMap<String, Object>();
        interpretation.put("currentValue", 5.4);
        interpretation.put("threshold", 4.8);
        interpretation.put("exceedance", 0.6);
        interpretation.put("exceedanceRatio", 0.125);
        interpretation.put("riskLevel", "medium");
        interpretation.put("candidateReason", "整体振动指标不能直接定位到单个构件，因此生成候选构件集和区域检查任务。");

        Map<String, Object> grounding = baseGrounding(
                "SHM.F3.A.GLOBAL.VIBRATION",
                "ZONE_VIB_F3A",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                6488202,
                "271aByp6H8SvKwpgVoiQvb",
                "default",
                "A-301",
                "F3-A 结构分区",
                0.86,
                "candidate_component_set",
                "candidate_set");
        grounding.put("zone", "F3-A 结构分区");
        grounding.put("candidateComponents", candidates);

        jdbcTemplate.update("INSERT INTO evidence_object(evidence_id, grouping_key, source_type, acquisition_mode, trigger_origin, evidence_type, severity, recorded_at, numeric_value, threshold_value, deviation_value, unit, confidence, location_hint, related_point_id, component_guid, component_name, zone_name, system_name, floor, room, partition_name, localization_level, target_granularity, candidate_targets_json, raw_record_ids_json, evidence_summary, trigger_condition, recommended_action, interpretation_json, grounding_json, trend_json) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                "EVI-F3A-VIB-001",
                "CASE-F3A-ZONE",
                "SHM",
                "continuous_monitoring",
                "SHM_alarm",
                "global_vibration_anomaly",
                "high",
                Timestamp.valueOf(base.plusMinutes(18)),
                BigDecimal.valueOf(5.4),
                BigDecimal.valueOf(4.8),
                BigDecimal.valueOf(0.6),
                "mm/s",
                BigDecimal.valueOf(0.86),
                "F3-A 结构分区",
                "ZONE_VIB_F3A",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                "F3-A 结构分区",
                "F3-A 结构分区",
                "结构系统 / 区域整体振动",
                "F3",
                "A-301",
                "F3-A 结构分区",
                "candidate_component_set",
                "candidate_set",
                json(candidates),
                json(recordIds),
                "F3-A 结构分区整体振动异常，不能直接判定为单构件损伤，应按候选构件集组织区域检查。",
                "整体振动指标 15 分钟均值 > 4.8 mm/s。",
                "生成区域级行动包，按照候选构件 B-12、B-18、P-03 的优先顺序进行检查。",
                json(interpretation),
                json(grounding),
                json(series));
    }

    private void seedTriggeredNdtCase() {
        LocalDateTime base = LocalDateTime.of(2026, 4, 26, 9, 30, 0);
        String recordId = "RDR-B18-NDT-001";
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("reportType", "ultrasonic_test_report");
        payload.put("defectGrade", 3);
        payload.put("triggeredBy", "PKG-B18-001");
        payload.put("fileName", "NDT_B18_follow_up_report.pdf");
        jdbcTemplate.update("INSERT INTO raw_data_record(record_id, source_type, acquisition_mode, trigger_origin, record_type, related_point_id, location_hint, recorded_at, record_summary, payload_json) VALUES(?,?,?,?,?,?,?,?,?,?)",
                recordId,
                "NDT",
                "triggered_follow_up",
                "previous_action_package",
                "ndt_report_pdf",
                "NDT_B18_FOLLOWUP",
                "F3-A 结构分区",
                Timestamp.valueOf(base),
                "主梁 B-18 触发式 NDT 复核报告",
                json(payload));

        List<Map<String, Object>> candidates = Collections.singletonList(candidate("主梁 B-18", "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a", 0.93));
        Map<String, Object> interpretation = new LinkedHashMap<String, Object>();
        interpretation.put("inspectionMethod", "ultrasonic_test");
        interpretation.put("finding", "梁端近支座区域存在需进一步确认的内部缺陷迹象。");
        interpretation.put("defectGrade", 3);
        interpretation.put("referencePackage", "PKG-B18-001");
        interpretation.put("riskLevel", "high");

        Map<String, Object> grounding = baseGrounding(
                "NDT.B18.UT.FOLLOWUP",
                "NDT_B18_FOLLOWUP",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                6488202,
                "271aByp6H8SvKwpgVoiQvb",
                "default",
                "A-301",
                "F3-A 结构分区",
                0.93,
                "direct_component",
                "component");

        jdbcTemplate.update("INSERT INTO evidence_object(evidence_id, grouping_key, source_type, acquisition_mode, trigger_origin, evidence_type, severity, recorded_at, numeric_value, threshold_value, deviation_value, unit, confidence, location_hint, related_point_id, component_guid, component_name, zone_name, system_name, floor, room, partition_name, localization_level, target_granularity, candidate_targets_json, raw_record_ids_json, evidence_summary, trigger_condition, recommended_action, interpretation_json, grounding_json, trend_json) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                "EVI-B18-NDT-001",
                "CASE-B18-NDT",
                "NDT",
                "triggered_follow_up",
                "previous_action_package",
                "ndt_follow_up_confirmation",
                "critical",
                Timestamp.valueOf(base),
                BigDecimal.valueOf(3.0),
                BigDecimal.valueOf(2.0),
                BigDecimal.valueOf(1.0),
                "grade",
                BigDecimal.valueOf(0.93),
                "F3-A 结构分区",
                "NDT_B18_FOLLOWUP",
                "870642fc-cc64-4873-953a-cea7f2d2aeef-0063008a",
                "主梁 B-18",
                "F3-A 结构分区",
                "结构系统 / 主梁",
                "F3",
                "A-301",
                "F3-A 结构分区",
                "direct_component",
                "component",
                json(candidates),
                json(Collections.singletonList(recordId)),
                "由前序行动包触发的 NDT 复核结果表明，主梁 B-18 存在需进一步处置的内部缺陷迹象。",
                "前序行动包 PKG-B18-001 要求执行超声检测复核。",
                "更新任务状态，要求专家确认缺陷等级并决定是否继续 NDT 或更新模型。",
                json(interpretation),
                json(grounding),
                json(Collections.emptyList()));
    }

    public Map<String, Object> groupRawAlarms() {
        jdbcTemplate.update("DELETE FROM action_recommendation");
        jdbcTemplate.update("DELETE FROM grouped_issue");

        List<Map<String, Object>> groups = jdbcTemplate.queryForList(
                "SELECT grouping_key, MIN(recorded_at) AS start_time, MAX(recorded_at) AS end_time, COUNT(*) AS evidence_count " +
                        "FROM evidence_object GROUP BY grouping_key ORDER BY MIN(recorded_at)");

        int index = 1;
        for (Map<String, Object> group : groups) {
            String groupingKey = str(group.get("grouping_key"));
            List<Map<String, Object>> evidences = jdbcTemplate.queryForList(
                    "SELECT * FROM evidence_object WHERE grouping_key = ? ORDER BY recorded_at", groupingKey);
            if (evidences.isEmpty()) {
                continue;
            }

            Map<String, Object> first = evidences.get(0);
            Map<String, Object> last = evidences.get(evidences.size() - 1);
            List<String> recordIds = new ArrayList<String>();
            List<String> evidenceIds = new ArrayList<String>();
            Set<String> sensorIds = new LinkedHashSet<String>();
            Set<String> groupingRules = new LinkedHashSet<String>();
            List<Map<String, Object>> candidates = readMapList(str(first.get("candidate_targets_json")));
            Map<String, Object> grounding = readMap(str(first.get("grounding_json")));

            for (Map<String, Object> evidence : evidences) {
                evidenceIds.add(str(evidence.get("evidence_id")));
                recordIds.addAll(readStringList(str(evidence.get("raw_record_ids_json"))));
                String relatedPointId = str(evidence.get("related_point_id"));
                if (!relatedPointId.isEmpty()) {
                    sensorIds.add(relatedPointId);
                }
            }

            String localizationLevel = str(first.get("localization_level"));
            if ("direct_component".equals(localizationLevel)) {
                groupingRules.add("sensor_repeat_10m");
            } else if ("candidate_component_set".equals(localizationLevel)) {
                groupingRules.add("system_floor_time_cluster");
                groupingRules.add("component_multi_metric");
            } else {
                groupingRules.add("open_duplicate_suppressed");
            }
            if (recordIds.size() > 1) {
                groupingRules.add("open_duplicate_suppressed");
            }

            String issueGroupId = "GI-" + String.format("%04d", index++);
            LocalDateTime start = toLocal(group.get("start_time"));
            LocalDateTime end = toLocal(group.get("end_time"));
            int duration = Math.max(1, (int) Duration.between(start, end).toMinutes() + 1);
            int rawRecordCount = recordIds.size();
            int suppressed = Math.max(0, rawRecordCount - evidences.size());
            String severity = highestSeverity(evidences);
            String primaryTargetName = str(first.get("component_name"));
            String targetSummary = buildTargetSummary(first, candidates);
            String componentGuid = str(first.get("component_guid"));
            Map<String, Object> mapping = findMappingBySensor(str(first.get("related_point_id")));
            if (mapping.isEmpty()) {
                mapping = findMappingByComponent(componentGuid);
            }

            jdbcTemplate.update("INSERT INTO grouped_issue(issue_group_id, component_guid, system_id, related_sensor_ids, raw_alarm_count, suppressed_count, highest_severity, start_time, end_time, duration, status, suspected_component, affected_components, model_status, source_type, acquisition_mode, trigger_origin, evidence_type, issue_title, location_hint, localization_level, target_granularity, primary_target_name, candidate_components_json, target_zone, target_system, target_summary, record_ids_json, evidence_ids_json, evidence_count, raw_data_record_count, evidence_summary, description, trigger_condition, recommended_action, current_value, threshold_value, exceedance, exceedance_ratio, unit, sensor_id, bas_point_name, floor, room, zone_name, partition_name, model_id, element_id, ifc_guid, grouping_rules_json, trend_json, grounding_json, confidence) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    issueGroupId,
                    componentGuid,
                    first.get("system_name"),
                    json(new ArrayList<String>(sensorIds)),
                    rawRecordCount,
                    suppressed,
                    severity,
                    Timestamp.valueOf(start),
                    Timestamp.valueOf(end),
                    duration,
                    "new",
                    primaryTargetName,
                    json(candidates),
                    "not_located",
                    first.get("source_type"),
                    first.get("acquisition_mode"),
                    first.get("trigger_origin"),
                    first.get("evidence_type"),
                    buildIssueTitle(first, candidates),
                    first.get("location_hint"),
                    localizationLevel,
                    first.get("target_granularity"),
                    primaryTargetName,
                    json(candidates),
                    first.get("zone_name"),
                    first.get("system_name"),
                    targetSummary,
                    json(recordIds),
                    json(evidenceIds),
                    evidences.size(),
                    rawRecordCount,
                    first.get("evidence_summary"),
                    first.get("evidence_summary"),
                    first.get("trigger_condition"),
                    first.get("recommended_action"),
                    first.get("numeric_value"),
                    first.get("threshold_value"),
                    first.get("deviation_value"),
                    ratio(first.get("deviation_value"), first.get("threshold_value")),
                    first.get("unit"),
                    first.get("related_point_id"),
                    mapping.get("bas_point_name"),
                    valueOr(first.get("floor"), mapping.get("floor")),
                    valueOr(first.get("room"), mapping.get("room")),
                    valueOr(first.get("zone_name"), mapping.get("zone")),
                    valueOr(first.get("partition_name"), mapping.get("zone")),
                    mapping.get("model_id"),
                    mapping.get("element_id"),
                    valueOr(grounding.get("ifcGuid"), mapping.get("ifc_guid")),
                    json(new ArrayList<String>(groupingRules)),
                    first.get("trend_json"),
                    json(grounding),
                    first.get("confidence"));

            createInitialRecommendation(issueGroupId, first, mapping, candidates);
        }

        return dashboard();
    }

    private void createInitialRecommendation(String issueGroupId, Map<String, Object> evidence, Map<String, Object> mapping, List<Map<String, Object>> candidates) {
        String localizationLevel = str(evidence.get("localization_level"));
        String accessType = str(mapping.get("access_type"));
        boolean constrained = isConstrained(accessType) || "candidate_component_set".equals(localizationLevel);
        String priorityScore = priorityFor(evidence);
        String dispatchReadiness = constrained ? "conditional" : "ready";
        String verificationMode = "direct_component".equals(localizationLevel) ? "direct_field_check" : "expert_review";
        if (constrained) {
            verificationMode = "candidate_component_set".equals(localizationLevel) ? "expert_review" : "constrained_case";
        }
        if ("triggered_follow_up".equals(str(evidence.get("acquisition_mode")))) {
            dispatchReadiness = "ready";
            verificationMode = "expert_review";
        }

        List<String> ruleTrace = new ArrayList<String>();
        ruleTrace.add("source_type = " + str(evidence.get("source_type")));
        ruleTrace.add("acquisition_mode = " + str(evidence.get("acquisition_mode")));
        ruleTrace.add("trigger_origin = " + str(evidence.get("trigger_origin")));
        ruleTrace.add("localization_level = " + localizationLevel);
        if (doubleVal(evidence.get("numeric_value")) > 0 || doubleVal(evidence.get("threshold_value")) > 0) {
            ruleTrace.add("超限比例 = " + percentText(ratio(evidence.get("deviation_value"), evidence.get("threshold_value"))));
        }
        if ("candidate_component_set".equals(localizationLevel) && !candidates.isEmpty()) {
            ruleTrace.add("候选对象数 = " + candidates.size());
        }
        ruleTrace.add("映射置信度 = " + percentText(doubleVal(evidence.get("confidence"))));

        List<String> historicalFeedback = historicalFeedback(
                str(evidence.get("component_guid")),
                str(evidence.get("related_point_id")),
                str(mapping.get("component_category")));

        String recommendedNextAction = str(evidence.get("recommended_action"));
        if (recommendedNextAction.isEmpty()) {
            recommendedNextAction = "生成可执行行动包。";
        }

        jdbcTemplate.update("INSERT INTO action_recommendation(issue_group_id, priority_score, verification_mode, dispatch_readiness, required_preparation, recommended_next_action, expert_decision, expert_note, current_value, threshold_value, exceedance, exceedance_ratio, trigger_condition, evidence_summary, initial_risk_level, rule_trace, historical_feedback) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                issueGroupId,
                priorityScore,
                verificationMode,
                dispatchReadiness,
                preparationFor(accessType, localizationLevel),
                recommendedNextAction,
                "confirm_system_recommendation",
                "",
                evidence.get("numeric_value"),
                evidence.get("threshold_value"),
                evidence.get("deviation_value"),
                ratio(evidence.get("deviation_value"), evidence.get("threshold_value")),
                evidence.get("trigger_condition"),
                evidence.get("evidence_summary"),
                riskLevelFor(evidence),
                json(ruleTrace),
                json(historicalFeedback));
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        Integer rawDataCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM raw_data_record", Integer.class);
        Integer groupedIssues = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM grouped_issue", Integer.class);
        Integer suppressed = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(suppressed_count),0) FROM grouped_issue", Integer.class);
        Integer ready = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM action_recommendation WHERE dispatch_readiness = 'ready'", Integer.class);
        Integer conditional = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM action_recommendation WHERE dispatch_readiness = 'conditional'", Integer.class);
        Integer hold = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM action_recommendation WHERE dispatch_readiness = 'hold'", Integer.class);
        result.put("rawDataRecords", nullToZero(rawDataCount));
        result.put("groupedEvidenceIssues", nullToZero(groupedIssues));
        result.put("suppressedEvidence", nullToZero(suppressed));
        result.put("ready", nullToZero(ready));
        result.put("conditional", nullToZero(conditional));
        result.put("hold", nullToZero(hold));
        return result;
    }

    public List<Map<String, Object>> issues() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT issue_group_id FROM grouped_issue ORDER BY start_time DESC");
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            result.add(issueDetail(str(row.get("issue_group_id"))));
        }
        return result;
    }

    public Map<String, Object> issueDetail(String issueGroupId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM grouped_issue WHERE issue_group_id = ? LIMIT 1", issueGroupId);
        if (rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> issue = rows.get(0);
        List<Map<String, Object>> recommendationRows = jdbcTemplate.queryForList("SELECT * FROM action_recommendation WHERE issue_group_id = ? LIMIT 1", issueGroupId);
        Map<String, Object> recommendation = recommendationRows.isEmpty() ? new LinkedHashMap<String, Object>() : recommendationRows.get(0);
        return toIssuePayload(issue, recommendation);
    }

    public Map<String, Object> saveRecommendation(String issueGroupId, Map<String, Object> payload) {
        jdbcTemplate.update("UPDATE action_recommendation SET priority_score=?, verification_mode=?, dispatch_readiness=?, required_preparation=?, recommended_next_action=?, expert_decision=?, expert_note=? WHERE issue_group_id=?",
                payload.get("priorityScore"),
                payload.get("verificationMode"),
                payload.get("dispatchReadiness"),
                payload.get("requiredPreparation"),
                payload.get("recommendedNextAction"),
                payload.get("expertDecision"),
                payload.get("expertNote"),
                issueGroupId);
        String readiness = str(payload.get("dispatchReadiness"));
        if (!readiness.isEmpty()) {
            jdbcTemplate.update("UPDATE grouped_issue SET status=? WHERE issue_group_id=?",
                    "hold".equals(readiness) ? "under_review" : "ready_for_field_verification",
                    issueGroupId);
        }
        return issueDetail(issueGroupId);
    }

    public Map<String, Object> generatePackage(Map<String, Object> payload) {
        String issueGroupId = str(payload.get("issueGroupId"));
        Map<String, Object> detail = issueDetail(issueGroupId);
        if (detail.isEmpty()) {
            return Collections.emptyMap();
        }

        String packageId = "PKG-" + System.currentTimeMillis();
        Map<String, Object> targetGrounding = map(detail.get("targetGrounding"));
        Map<String, Object> dispatchCard = map(detail.get("dispatchCard"));
        String targetGranularity = str(detail.get("targetGranularity"));
        String verificationMode = str(dispatchCard.get("verificationMode"));
        String packageType = "component".equals(targetGranularity) ? "component_package" : "zone_package";
        List<String> checklist = checklistFor(targetGranularity, verificationMode);
        Map<String, Object> template = feedbackTemplate();
        String targetSummary = str(detail.get("targetSummary"));
        if (targetSummary.isEmpty()) {
            targetSummary = str(detail.get("assetName"));
        }

        jdbcTemplate.update("INSERT INTO action_package(package_id, issue_group_id, package_type, target_granularity, target_summary, component_guid, candidate_components_json, sensor_id, alarm_summary, evidence_summary, floor, room, zone, priority_score, dispatch_readiness, required_preparation, checklist, feedback_template, reference_snapshot_url, feasibility_status, feasibility_note, evidence_source, acquisition_mode, trigger_origin, expert_note, status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                packageId,
                issueGroupId,
                packageType,
                targetGranularity,
                targetSummary,
                detail.get("componentGuid"),
                json(detail.get("candidateComponents")),
                detail.get("sensorId"),
                detail.get("description"),
                detail.get("evidenceSummary"),
                detail.get("floor"),
                detail.get("room"),
                detail.get("zone"),
                dispatchCard.get("priorityScore"),
                dispatchCard.get("dispatchReadiness"),
                dispatchCard.get("requiredPreparation"),
                json(checklist),
                json(template),
                payload.get("referenceSnapshotUrl"),
                payload.get("feasibilityStatus"),
                payload.get("feasibilityNote"),
                detail.get("sourceType"),
                detail.get("acquisitionMode"),
                detail.get("triggerOrigin"),
                dispatchCard.get("expertNote"),
                "generated");

        jdbcTemplate.update("UPDATE grouped_issue SET status='ready_for_field_verification' WHERE issue_group_id=?", issueGroupId);
        return packageDetail(packageId);
    }

    public Map<String, Object> packageDetail(String packageId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM action_package WHERE package_id = ? LIMIT 1", packageId);
        if (rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> row = new LinkedHashMap<String, Object>(rows.get(0));
        Map<String, Object> issue = issueDetail(str(row.get("issue_group_id")));
        row.put("packageId", row.get("package_id"));
        row.put("issueGroupId", row.get("issue_group_id"));
        row.put("componentGuid", row.get("component_guid"));
        row.put("sensorId", row.get("sensor_id"));
        row.put("packageType", row.get("package_type"));
        row.put("targetGranularity", row.get("target_granularity"));
        row.put("targetSummary", row.get("target_summary"));
        row.put("candidateComponents", readMapList(str(row.get("candidate_components_json"))));
        row.put("checklist", readStringList(str(row.get("checklist"))));
        row.put("feedbackTemplate", readMap(str(row.get("feedback_template"))));
        row.put("feedback_template", row.get("feedbackTemplate"));
        row.put("dispatchCard", issue.get("dispatchCard"));
        row.put("targetGrounding", issue.get("targetGrounding"));
        row.put("sourceType", issue.get("sourceType"));
        row.put("acquisitionMode", issue.get("acquisitionMode"));
        row.put("triggerOrigin", issue.get("triggerOrigin"));
        row.put("evidenceType", issue.get("evidenceType"));
        row.put("evidenceSummary", valueOr(row.get("evidence_summary"), issue.get("evidenceSummary")));
        row.put("description", issue.get("description"));
        row.put("currentValue", issue.get("currentValue"));
        row.put("threshold", issue.get("threshold"));
        return row;
    }

    public List<Map<String, Object>> packages() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT package_id FROM action_package ORDER BY created_at DESC");
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : rows) {
            result.add(packageDetail(str(row.get("package_id"))));
        }
        return result;
    }

    public Map<String, Object> submitFeedback(Map<String, Object> payload) {
        String packageId = str(payload.get("packageId"));
        if (packageId.isEmpty()) {
            return Collections.emptyMap();
        }

        String feedbackId = "FB-" + System.currentTimeMillis();
        jdbcTemplate.update("INSERT INTO field_feedback(feedback_id, package_id, verification_result, action_required, actual_difficulty, preparation_used, note, photo_url) VALUES(?,?,?,?,?,?,?,?)",
                feedbackId,
                packageId,
                payload.get("verificationResult"),
                payload.get("actionRequired"),
                payload.get("actualDifficulty"),
                payload.get("preparationUsed"),
                payload.get("note"),
                payload.get("photoUrl"));
        jdbcTemplate.update("UPDATE action_package SET status='feedback_submitted' WHERE package_id=?", packageId);

        List<Map<String, Object>> pkgRows = jdbcTemplate.queryForList("SELECT issue_group_id FROM action_package WHERE package_id = ? LIMIT 1", packageId);
        if (!pkgRows.isEmpty()) {
            jdbcTemplate.update("UPDATE grouped_issue SET status='verified' WHERE issue_group_id=?", pkgRows.get(0).get("issue_group_id"));
        }

        updateRuleStats(packageId, payload);

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("feedbackId", feedbackId);
        result.put("package", packageDetail(packageId));
        return result;
    }

    private void updateRuleStats(String packageId, Map<String, Object> payload) {
        Map<String, Object> pkg = packageDetail(packageId);
        if (pkg.isEmpty()) {
            return;
        }
        String componentGuid = str(pkg.get("component_guid"));
        String sensorId = str(pkg.get("sensor_id"));
        String evidenceType = str(pkg.get("evidenceType"));

        List<Map<String, Object>> mappings = jdbcTemplate.queryForList("SELECT * FROM sensor_mapping WHERE component_guid = ? AND sensor_id = ? LIMIT 1", componentGuid, sensorId);
        String category = mappings.isEmpty() ? "" : str(mappings.get(0).get("component_category"));

        jdbcTemplate.update("INSERT INTO rule_feedback_stats(component_guid, component_category, sensor_id, evidence_type) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE component_category=VALUES(component_category), evidence_type=VALUES(evidence_type), last_updated=CURRENT_TIMESTAMP",
                componentGuid,
                category,
                sensorId,
                evidenceType);

        String verificationResult = str(payload.get("verificationResult"));
        String actionRequired = str(payload.get("actionRequired"));
        String actualDifficulty = str(payload.get("actualDifficulty"));

        if ("no_abnormality_false_alarm".equals(verificationResult)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET false_alarm_count = false_alarm_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
        if ("sensor_fault".equals(verificationResult)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET sensor_fault_count = sensor_fault_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
        if ("environmental_operational_effect".equals(verificationResult)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET environmental_effect_count = environmental_effect_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
        if ("confirmed_damage".equals(verificationResult)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET confirmed_damage_count = confirmed_damage_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
        if ("model_inconsistency".equals(verificationResult) || "update_bim_model".equals(actionRequired)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET model_update_required_count = model_update_required_count + 1, inconsistent_count = inconsistent_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
        if ("difficult".equals(actualDifficulty) || "inaccessible".equals(actualDifficulty)) {
            jdbcTemplate.update("UPDATE rule_feedback_stats SET access_difficulty_count = access_difficulty_count + 1 WHERE component_guid = ? AND sensor_id = ?", componentGuid, sensorId);
        }
    }

    public List<Map<String, Object>> feedbackStats() {
        return jdbcTemplate.queryForList("SELECT * FROM rule_feedback_stats ORDER BY last_updated DESC");
    }

    private Map<String, Object> toIssuePayload(Map<String, Object> issue, Map<String, Object> recommendation) {
        String severity = str(issue.get("highest_severity"));
        String level = ("critical".equals(severity) || "high".equals(severity)) ? "critical" : "warning";
        String componentGuid = str(issue.get("component_guid"));
        Map<String, Object> properties = findComponentProperties(componentGuid);
        Map<String, Object> grounding = readMap(str(issue.get("grounding_json")));
        List<Map<String, Object>> candidates = readMapList(str(issue.get("candidate_components_json")));
        List<String> ruleTrace = readStringList(str(recommendation.get("rule_trace")));
        List<String> historicalFeedback = readStringList(str(recommendation.get("historical_feedback")));

        Map<String, Object> dispatchCard = new LinkedHashMap<String, Object>();
        dispatchCard.put("priorityScore", valueOr(recommendation.get("priority_score"), "Medium"));
        dispatchCard.put("verificationMode", valueOr(recommendation.get("verification_mode"), "expert_review"));
        dispatchCard.put("dispatchReadiness", valueOr(recommendation.get("dispatch_readiness"), "conditional"));
        dispatchCard.put("requiredPreparation", valueOr(recommendation.get("required_preparation"), "none"));
        dispatchCard.put("recommendedNextAction", valueOr(recommendation.get("recommended_next_action"), issue.get("recommended_action")));
        dispatchCard.put("expertDecision", valueOr(recommendation.get("expert_decision"), ""));
        dispatchCard.put("expertNote", valueOr(recommendation.get("expert_note"), ""));
        dispatchCard.put("ruleTrace", ruleTrace);
        dispatchCard.put("historicalFeedback", historicalFeedback);
        dispatchCard.put("sourceType", issue.get("source_type"));
        dispatchCard.put("acquisitionMode", issue.get("acquisition_mode"));
        dispatchCard.put("triggerOrigin", issue.get("trigger_origin"));
        dispatchCard.put("localizationLevel", issue.get("localization_level"));
        dispatchCard.put("targetSummary", issue.get("target_summary"));

        grounding.put("componentGuid", valueOr(grounding.get("componentGuid"), componentGuid));
        grounding.put("elementId", valueOr(grounding.get("elementId"), issue.get("element_id")));
        grounding.put("modelId", valueOr(grounding.get("modelId"), issue.get("model_id")));
        grounding.put("ifcGuid", valueOr(grounding.get("ifcGuid"), issue.get("ifc_guid")));
        grounding.put("room", valueOr(grounding.get("room"), issue.get("room")));
        grounding.put("partition", valueOr(grounding.get("partition"), issue.get("partition_name")));
        grounding.put("confidence", doubleVal(valueOr(grounding.get("confidence"), issue.get("confidence"))));
        grounding.put("localizationLevel", issue.get("localization_level"));
        grounding.put("targetGranularity", issue.get("target_granularity"));
        grounding.put("zone", issue.get("target_zone"));
        grounding.put("system", issue.get("target_system"));
        grounding.put("candidateComponents", candidates);

        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("id", issue.get("issue_group_id"));
        item.put("issueGroupId", issue.get("issue_group_id"));
        item.put("level", level);
        item.put("kind", "continuous_monitoring".equals(str(issue.get("acquisition_mode"))) ? "realtime" : "predicted");
        item.put("intakeSources", intakeSources(issue));
        item.put("title", issue.get("issue_title"));
        item.put("assetName", issue.get("primary_target_name"));
        item.put("elementId", str(issue.get("element_id")));
        item.put("componentGuid", componentGuid);
        item.put("modelId", issue.get("model_id"));
        item.put("sensorType", evidenceLabel(str(issue.get("evidence_type"))));
        item.put("sensorId", valueOr(issue.get("sensor_id"), ""));
        item.put("basPoint", valueOr(issue.get("bas_point_name"), ""));
        item.put("sensorTag", valueOr(issue.get("sensor_id"), ""));
        item.put("unit", valueOr(issue.get("unit"), ""));
        item.put("currentValue", doubleVal(issue.get("current_value")));
        item.put("threshold", doubleVal(issue.get("threshold_value")));
        item.put("system", valueOr(issue.get("target_system"), ""));
        item.put("floor", valueOr(issue.get("floor"), ""));
        item.put("zone", valueOr(issue.get("zone_name"), issue.get("target_zone")));
        item.put("room", valueOr(issue.get("room"), ""));
        item.put("partition", valueOr(issue.get("partition_name"), issue.get("target_zone")));
        item.put("time", format(issue.get("start_time")));
        item.put("description", issue.get("description"));
        item.put("triggerReason", issue.get("trigger_condition"));
        item.put("continuousMinutes", intVal(issue.get("duration")));
        item.put("evidenceSummary", issue.get("evidence_summary"));
        item.put("recommendedAction", issue.get("recommended_action"));
        item.put("trend", readMapList(str(issue.get("trend_json"))));
        item.put("rawAlarmCount", intVal(issue.get("raw_data_record_count")));
        item.put("rawDataRecordCount", intVal(issue.get("raw_data_record_count")));
        item.put("suppressedCount", intVal(issue.get("suppressed_count")));
        item.put("relatedAlarmIds", readStringList(str(issue.get("record_ids_json"))));
        item.put("groupingRules", readStringList(str(issue.get("grouping_rules_json"))));
        item.put("targetGrounding", grounding);
        item.put("dispatchCard", dispatchCard);
        item.put("ruleTrace", ruleTrace);
        item.put("historicalFeedback", historicalFeedback);
        item.put("properties", properties);

        item.put("sourceType", issue.get("source_type"));
        item.put("acquisitionMode", issue.get("acquisition_mode"));
        item.put("triggerOrigin", issue.get("trigger_origin"));
        item.put("evidenceType", issue.get("evidence_type"));
        item.put("evidenceTypeLabel", evidenceLabel(str(issue.get("evidence_type"))));
        item.put("locationHint", issue.get("location_hint"));
        item.put("localizationLevel", issue.get("localization_level"));
        item.put("targetGranularity", issue.get("target_granularity"));
        item.put("candidateComponents", candidates);
        item.put("candidateConfidence", maxCandidateConfidence(candidates));
        item.put("evidenceCount", intVal(issue.get("evidence_count")));
        item.put("targetSummary", issue.get("target_summary"));
        item.put("riskLevel", recommendation.get("initial_risk_level"));
        item.put("modelStatus", issue.get("model_status"));
        return item;
    }

    private List<String> intakeSources(Map<String, Object> issue) {
        String sourceType = str(issue.get("source_type"));
        if ("SHM".equals(sourceType)) {
            return Arrays.asList("iot_sensor", "bas_bms");
        }
        if ("NDT".equals(sourceType)) {
            return Arrays.asList("field_feedback", "cmms");
        }
        if ("UAV".equals(sourceType)) {
            return Collections.singletonList("cmms");
        }
        return Collections.singletonList("bim_rule");
    }

    private Map<String, Object> findMappingBySensor(String sensorId) {
        if (sensorId.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM sensor_mapping WHERE sensor_id = ? LIMIT 1", sensorId);
        return rows.isEmpty() ? Collections.<String, Object>emptyMap() : rows.get(0);
    }

    private Map<String, Object> findMappingByComponent(String componentGuid) {
        if (componentGuid.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM sensor_mapping WHERE component_guid = ? LIMIT 1", componentGuid);
        return rows.isEmpty() ? Collections.<String, Object>emptyMap() : rows.get(0);
    }

    private Map<String, Object> findComponentProperties(String componentGuid) {
        if (componentGuid.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM bim_element_property WHERE unique_id = ? LIMIT 1", componentGuid);
        if (rows.isEmpty()) {
            Map<String, Object> fallback = new LinkedHashMap<String, Object>();
            fallback.put("component_guid", componentGuid);
            fallback.put("source", "sensor_mapping");
            return fallback;
        }
        return rows.get(0);
    }

    private List<String> historicalFeedback(String componentGuid, String sensorId, String category) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM rule_feedback_stats WHERE component_guid = ? OR component_category = ? OR sensor_id = ?",
                componentGuid, category, sensorId);
        int falseAlarm = 0;
        int sensorFault = 0;
        int environmental = 0;
        int access = 0;
        int modelUpdate = 0;
        int confirmedDamage = 0;
        List<String> messages = new ArrayList<String>();
        for (Map<String, Object> row : rows) {
            falseAlarm += intVal(row.get("false_alarm_count"));
            sensorFault += intVal(row.get("sensor_fault_count"));
            environmental += intVal(row.get("environmental_effect_count"));
            access += intVal(row.get("access_difficulty_count"));
            modelUpdate += intVal(row.get("model_update_required_count"));
            confirmedDamage += intVal(row.get("confirmed_damage_count"));
        }
        if (falseAlarm > 0) {
            messages.add("同类异常历史误报 " + falseAlarm + " 次。");
        }
        if (sensorFault > 0) {
            messages.add("该证据源存在传感器故障历史 " + sensorFault + " 次。");
        }
        if (environmental > 0) {
            messages.add("历史上有 " + environmental + " 次被判为环境/运营影响。");
        }
        if (access > 0) {
            messages.add("该类对象历史上常需要接近条件检查。");
        }
        if (modelUpdate > 0) {
            messages.add("该对象历史上有 " + modelUpdate + " 次需要更新 BIM 模型。");
        }
        if (confirmedDamage > 0) {
            messages.add("该对象历史上确认真实损伤 " + confirmedDamage + " 次。");
        }
        return messages;
    }

    private List<String> checklistFor(String targetGranularity, String verificationMode) {
        if ("candidate_set".equals(targetGranularity) || "zone".equals(targetGranularity)) {
            return Arrays.asList(
                    "核对检查区域是否到达指定楼层 / 房间 / 分区",
                    "按推荐顺序检查候选构件",
                    "记录候选对象中最可疑的异常位置",
                    "拍照或视频回传",
                    "提交结构化反馈");
        }
        if ("constrained_case".equals(verificationMode)) {
            return Arrays.asList(
                    "核对是否具备接近条件",
                    "核对是否存在遮挡",
                    "确认是否需要检修口 / 梯具 / 停机 / 专用工具",
                    "记录实际核验难度",
                    "拍照回传");
        }
        return Arrays.asList(
                "核对目标构件 / 设备是否存在",
                "核对标签 / 编号是否一致",
                "核对现场位置是否与 BIM 一致",
                "核对当前物理状态",
                "拍照回传");
    }

    private Map<String, Object> feedbackTemplate() {
        Map<String, Object> template = new LinkedHashMap<String, Object>();
        template.put("verification_result", Arrays.asList(
                "confirmed_damage",
                "no_abnormality_false_alarm",
                "sensor_fault",
                "environmental_operational_effect",
                "model_inconsistency",
                "unresolved"));
        template.put("action_required", Arrays.asList(
                "update_bim_model",
                "rectify_field_condition",
                "further_ndt",
                "continue_monitoring",
                "close_task"));
        template.put("actual_difficulty", Arrays.asList("easy", "difficult", "inaccessible"));
        template.put("preparation_used", Arrays.asList("none", "ladder", "shutdown", "access-panel", "special-tool"));
        return template;
    }

    private boolean isConstrained(String accessType) {
        return "ceiling".equals(accessType) || "shaft".equals(accessType) || "narrow_area".equals(accessType) || "facade".equals(accessType);
    }

    private String preparationFor(String accessType, String localizationLevel) {
        if ("candidate_component_set".equals(localizationLevel)) {
            return "access-check";
        }
        if ("ceiling".equals(accessType)) return "access-panel";
        if ("shaft".equals(accessType) || "narrow_area".equals(accessType)) return "special-tool";
        if ("facade".equals(accessType) || "roof".equals(accessType)) return "ladder";
        return "none";
    }

    private String priorityFor(Map<String, Object> evidence) {
        String severity = str(evidence.get("severity"));
        if ("critical".equals(severity) || "high".equals(severity)) return "High";
        if ("medium".equals(severity) || "warning".equals(severity)) return "Medium";
        return "Low";
    }

    private String riskLevelFor(Map<String, Object> evidence) {
        String severity = str(evidence.get("severity"));
        if ("critical".equals(severity)) return "critical";
        if ("high".equals(severity)) return "high";
        if ("medium".equals(severity)) return "medium";
        return "low";
    }

    private String buildIssueTitle(Map<String, Object> evidence, List<Map<String, Object>> candidates) {
        String type = str(evidence.get("evidence_type"));
        if ("stress_threshold_exceedance".equals(type)) {
            return str(evidence.get("component_name")) + " 应力超限";
        }
        if ("global_vibration_anomaly".equals(type)) {
            return str(evidence.get("zone_name")) + " 整体振动异常";
        }
        if ("ndt_follow_up_confirmation".equals(type)) {
            return str(evidence.get("component_name")) + " NDT 复核异常";
        }
        if (!candidates.isEmpty()) {
            return str(evidence.get("zone_name")) + " 候选构件异常";
        }
        return str(evidence.get("component_name")) + " 异常证据";
    }

    private String buildTargetSummary(Map<String, Object> evidence, List<Map<String, Object>> candidates) {
        String localizationLevel = str(evidence.get("localization_level"));
        if ("candidate_component_set".equals(localizationLevel)) {
            List<String> names = new ArrayList<String>();
            for (Map<String, Object> candidate : candidates) {
                names.add(str(candidate.get("name")));
            }
            return str(evidence.get("zone_name")) + " 候选构件集：" + String.join("、", names);
        }
        if ("zone_level".equals(localizationLevel)) {
            return "检查区域：" + str(evidence.get("zone_name"));
        }
        if ("system_level".equals(localizationLevel)) {
            return "检查系统：" + str(evidence.get("system_name"));
        }
        return "检查构件：" + str(evidence.get("component_name"));
    }

    private Map<String, Object> baseGrounding(String basPoint,
                                              String sensorId,
                                              String componentGuid,
                                              int elementId,
                                              String ifcGuid,
                                              String modelId,
                                              String room,
                                              String partition,
                                              double confidence,
                                              String localizationLevel,
                                              String targetGranularity) {
        Map<String, Object> grounding = new LinkedHashMap<String, Object>();
        grounding.put("basPoint", basPoint);
        grounding.put("iotSensorTag", sensorId);
        grounding.put("componentGuid", componentGuid);
        grounding.put("elementId", String.valueOf(elementId));
        grounding.put("modelId", modelId);
        grounding.put("ifcGuid", ifcGuid);
        grounding.put("room", room);
        grounding.put("partition", partition);
        grounding.put("confidence", confidence);
        grounding.put("localizationLevel", localizationLevel);
        grounding.put("targetGranularity", targetGranularity);
        return grounding;
    }

    private Map<String, Object> candidate(String name, String componentGuid, double confidence) {
        Map<String, Object> candidate = new LinkedHashMap<String, Object>();
        candidate.put("name", name);
        candidate.put("componentGuid", componentGuid);
        candidate.put("confidence", confidence);
        return candidate;
    }

    private String evidenceLabel(String evidenceType) {
        if ("stress_threshold_exceedance".equals(evidenceType)) return "应力超限证据";
        if ("global_vibration_anomaly".equals(evidenceType)) return "整体振动异常证据";
        if ("ndt_follow_up_confirmation".equals(evidenceType)) return "NDT 复核证据";
        if ("suspected_crack".equals(evidenceType)) return "疑似裂缝证据";
        return evidenceType.replace('_', ' ');
    }

    private String highestSeverity(List<Map<String, Object>> rows) {
        String max = "low";
        for (Map<String, Object> row : rows) {
            max = maxSeverity(max, str(row.get("severity")));
        }
        return max;
    }

    private String maxSeverity(String a, String b) {
        return severityRank(a) >= severityRank(b) ? a : b;
    }

    private int severityRank(String severity) {
        if ("critical".equals(severity)) return 4;
        if ("high".equals(severity)) return 3;
        if ("medium".equals(severity) || "warning".equals(severity)) return 2;
        return 1;
    }

    private double maxCandidateConfidence(List<Map<String, Object>> candidates) {
        double max = 0;
        for (Map<String, Object> candidate : candidates) {
            max = Math.max(max, doubleVal(candidate.get("confidence")));
        }
        return max;
    }

    private double ratio(Object numerator, Object denominator) {
        double den = doubleVal(denominator);
        if (den == 0) return 0;
        return round(doubleVal(numerator) / den);
    }

    private String percentText(double value) {
        return Math.round(value * 1000.0) / 10.0 + "%";
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private Object valueOr(Object first, Object second) {
        String text = str(first);
        return text.isEmpty() ? second : first;
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }

    private List<String> readStringList(String json) {
        try {
            if (json == null || json.trim().isEmpty()) return new ArrayList<String>();
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return new ArrayList<String>();
        }
    }

    private List<Map<String, Object>> readMapList(String json) {
        try {
            if (json == null || json.trim().isEmpty()) return new ArrayList<Map<String, Object>>();
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            return new ArrayList<Map<String, Object>>();
        }
    }

    private Map<String, Object> readMap(String json) {
        try {
            if (json == null || json.trim().isEmpty()) return new LinkedHashMap<String, Object>();
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return new LinkedHashMap<String, Object>();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return new LinkedHashMap<String, Object>();
    }

    private LocalDateTime toLocal(Object value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toLocalDateTime();
        }
        if (value instanceof java.sql.Date) {
            return ((java.sql.Date) value).toLocalDate().atStartOfDay();
        }
        if (value instanceof java.util.Date) {
            return new Timestamp(((java.util.Date) value).getTime()).toLocalDateTime();
        }
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof java.time.LocalDate) {
            return ((java.time.LocalDate) value).atStartOfDay();
        }

        String text = str(value).trim();
        if (text.isEmpty()) {
            return LocalDateTime.now();
        }

        text = text.replace('T', ' ');
        if (text.length() >= 19) {
            return LocalDateTime.parse(text.substring(0, 19), DATE_TIME);
        }
        if (text.length() == 10) {
            return java.time.LocalDate.parse(text).atStartOfDay();
        }
        if (text.length() == 16) {
            return LocalDateTime.parse(text + ":00", DATE_TIME);
        }
        return Timestamp.valueOf(text).toLocalDateTime();
    }

    private String format(Object value) {
        if (value == null) return "";
        return toLocal(value).format(DATE_TIME);
    }

    private String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private int intVal(Object value) {
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(str(value));
        } catch (Exception e) {
            return 0;
        }
    }

    private double doubleVal(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(str(value));
        } catch (Exception e) {
            return 0;
        }
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
