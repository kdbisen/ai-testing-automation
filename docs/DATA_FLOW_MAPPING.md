# Complete Data Flow Mapping: ESP → Dashboard

## 🎯 **Field Roles & Usage**

### **Variable Fields:**
1. **`ID`** - Database primary key (auto-generated, internal use only)
2. **`VARIABLE_ID`** - Business identifier (e.g., "temp_sensor_01") - unique within device
3. **`IDENTIFIER`** - External system identifier (e.g., "SENSOR_TEMP_001") - **USED IN ESP CODE**
4. **`NAME`** - Display name (e.g., "Temperature Sensor") - shown in UI

### **Command Fields:**
1. **`ID`** - Database primary key (auto-generated, internal use only)
2. **`COMMAND_ID`** - Business identifier (e.g., "start_pump") - unique within device
3. **`IDENTIFIER`** - External system identifier (e.g., "CMD_PUMP_START") - **USED IN ESP CODE**
4. **`NAME`** - Display name (e.g., "Start Pump") - shown in UI

---

## 🔄 **Complete Data Flow**

### **1. ESP Device → MQTT Broker**

**ESP Code Example:**
```cpp
// ESP32 code uses the IDENTIFIER field
String temperatureSensorId = "SENSOR_TEMP_001";  // From identifier field
String pumpCommandId = "CMD_PUMP_START";         // From identifier field

// Publish sensor data
void publishSensorData() {
  float temp = readTemperature();
  
  String topic = "adyanta/devices/" + deviceUuid + "/data";
  String payload = "{"
    "\"deviceUuid\":\"" + deviceUuid + "\","
    "\"variableIdentifier\":\"" + temperatureSensorId + "\","
    "\"value\":\"" + String(temp) + "\","
    "\"timestamp\":\"" + getCurrentTimestamp() + "\","
    "\"quality\":\"GOOD\","
    "\"source\":\"ESP32\""
  "}";
  
  mqttClient.publish(topic, payload);
}

// Subscribe to commands
void onCommandReceived(String topic, String payload) {
  if (payload.indexOf(pumpCommandId) != -1) {
    startPump();
  }
}
```

**MQTT Topic Structure:**
```
adyanta/devices/{deviceUuid}/data     # Sensor data
adyanta/devices/{deviceUuid}/cmd      # Commands to device
adyanta/devices/{deviceUuid}/status   # Device status
```

### **2. MQTT Broker → Backend Processing**

**Message Processing Flow:**
```
MQTT Message → DatabaseSaveHandler → IoTVariableData Entity → MySQL Database
```

**Key Processing Steps:**
1. **Extract deviceUuid** from MQTT topic
2. **Find device** by deviceUuid
3. **Extract variableIdentifier** from payload
4. **Find variable** by identifier (using `v.identifier = variableIdentifier`)
5. **Create IoTVariableData** record
6. **Save to database** with proper relationships

**Database Storage:**
```sql
-- iot_variable_data table
INSERT INTO iot_variable_data (
    device_id,           -- Links to iot_devices.id
    device_variable_id,  -- Links to iot_device_variables.id
    value,              -- Actual sensor value
    timestamp,          -- When data was collected
    quality,            -- GOOD/BAD/UNCERTAIN
    source,             -- MQTT/HTTP/etc
    raw_data            -- Original MQTT payload
) VALUES (
    (SELECT id FROM iot_devices WHERE device_uuid = ?),
    (SELECT id FROM iot_device_variables WHERE device_id = ? AND identifier = ?),
    ?,
    ?,
    ?,
    ?,
    ?
);
```

### **3. Backend → Dashboard Data Retrieval**

**API Endpoints:**
```
GET /api/iot/v2/timeseries/device/{deviceId}/chart
GET /api/iot/v2/timeseries/device/{deviceId}/variable/{variableIdentifier}
```

**Data Retrieval Process:**
1. **Find device** by deviceId
2. **Get all variables** for the device
3. **Query iot_variable_data** with proper joins
4. **Group by timestamp** for chart data
5. **Format for frontend** consumption

**Response Format:**
```json
{
  "chartData": [
    {
      "timestamp": "2024-01-15T10:30:00Z",
      "SENSOR_TEMP_001": 25.5,
      "SENSOR_HUM_002": 60.2,
      "SENSOR_PRESS_003": 1013.25
    }
  ],
  "tableData": [
    {
      "timestamp": "2024-01-15T10:30:00Z",
      "variableIdentifier": "SENSOR_TEMP_001",
      "variableName": "Temperature Sensor",
      "value": 25.5,
      "unit": "°C",
      "quality": "GOOD"
    }
  ]
}
```

---

## 📊 **Dashboard Integration**

### **Time Series Charts:**
- **X-axis:** Timestamp
- **Y-axis:** Values from multiple variables
- **Series:** Each variable identifier becomes a chart series
- **Data source:** `chartData` from API response

### **Data Tables:**
- **Columns:** Timestamp, Variable Name, Value, Unit, Quality
- **Data source:** `tableData` from API response
- **Sorting:** By timestamp (ASC/DESC)
- **Filtering:** By time range, variable, quality

### **Real-time Updates:**
- **WebSocket:** Push new data points as they arrive
- **Auto-refresh:** Poll API every 30 seconds
- **Live indicators:** Show data freshness status

---

## 🔧 **Configuration & Setup**

### **Device Configuration:**
1. **Create device** with deviceUuid
2. **Add variables** with proper identifiers
3. **Configure MQTT topics** for data/commands
4. **Set up data validation** rules

### **ESP Code Setup:**
1. **Get deviceUuid** from device configuration
2. **Use identifier field** for MQTT communication
3. **Implement proper JSON payload** format
4. **Handle command responses** correctly

### **Dashboard Setup:**
1. **Select device** from device list
2. **Load time series data** for all variables
3. **Display charts and tables** with proper formatting
4. **Enable real-time updates** via WebSocket

---

## ✅ **Data Consistency Checklist**

### **ESP Code:**
- [ ] Uses `identifier` field for MQTT communication
- [ ] Sends proper JSON payload format
- [ ] Includes deviceUuid in all messages
- [ ] Handles command responses correctly

### **Backend:**
- [ ] Processes MQTT messages correctly
- [ ] Maps identifier to variable properly
- [ ] Stores data with correct relationships
- [ ] Provides time series API endpoints

### **Frontend:**
- [ ] Displays data in time series format
- [ ] Shows proper variable names and units
- [ ] Handles real-time updates
- [ ] Provides proper error handling

---

## 🚀 **Example Complete Flow**

### **1. Device Setup:**
```
Device: "Weather Station 001"
Device UUID: "ws-001-uuid"
Variables:
  - Name: "Temperature Sensor"
    Variable ID: "temp_sensor_01"
    Identifier: "SENSOR_TEMP_001"
  - Name: "Humidity Sensor"
    Variable ID: "humidity_sensor_01"
    Identifier: "SENSOR_HUM_001"
```

### **2. ESP Code:**
```cpp
// Publish temperature data
String topic = "adyanta/devices/ws-001-uuid/data";
String payload = "{"
  "\"deviceUuid\":\"ws-001-uuid\","
  "\"variableIdentifier\":\"SENSOR_TEMP_001\","
  "\"value\":\"25.5\","
  "\"timestamp\":\"2024-01-15T10:30:00Z\","
  "\"quality\":\"GOOD\","
  "\"source\":\"ESP32\""
"}";
mqttClient.publish(topic, payload);
```

### **3. Backend Processing:**
```
1. Receive MQTT message
2. Extract deviceUuid: "ws-001-uuid"
3. Find device: Weather Station 001
4. Extract variableIdentifier: "SENSOR_TEMP_001"
5. Find variable: temp_sensor_01
6. Save to iot_variable_data table
```

### **4. Dashboard Display:**
```
Chart: Temperature over time
Table: 
| Timestamp | Variable | Value | Unit | Quality |
|-----------|----------|-------|------|---------|
| 10:30:00  | Temperature Sensor | 25.5 | °C | GOOD |
| 10:31:00  | Temperature Sensor | 25.7 | °C | GOOD |
```

This ensures complete data consistency from ESP devices to the dashboard! 🎯

