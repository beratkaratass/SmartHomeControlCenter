# Smart Home (IoT) Control Center

**SEN3006 – Software Architecture · Java Design Pattern Project**

A central controller for IoT devices that speak **different, incompatible
protocols** (a Philips lamp, a Toshiba air‑conditioner, a Hikvision security
camera). The system unifies them behind one interface, lets every action be
**undone/redone**, and exposes whole‑home **scenes** through a single simple
entry point.

---

## Design patterns used

| Pattern | Type | Role in this project |
|---|---|---|
| **Adapter** | Structural | Wraps each vendor SDK (`switchOn`, `start`, `powerUp`, …) into one common `SmartDevice` protocol so the rest of the system is vendor‑agnostic. |
| **Facade** | Structural | `SmartHomeFacade` hides a multi‑device subsystem behind friendly one‑line scenes: `arriveHome()`, `leaveHome()`, `movieNight()`, `goodNight()`. |
| **Command** | Behavioral | Every request (turn on, set brightness, set temperature…) becomes an object with `execute()` + `undo()`. `SmartHomeController` keeps undo/redo history. |

> The assignment required **at least two** patterns (Facade + Command). Adapter
> is added because the core problem — *devices with different protocols* — is
> exactly what Adapter solves, and it makes Facade/Command depend only on
> abstractions (creativity / extra robustness).

---

## How to run

Requires **JDK 8 or later** (`java`, `javac` on PATH).

```bash
# macOS / Linux
./run.sh            # launches the modern Swing UI (default)
./run.sh cli        # runs the console demo (Main.java)

# Windows
run.bat             # UI
run.bat cli         # console demo
```

Manual:

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out com.smarthome.ui.SmartHomeApp   # GUI
java -cp out com.smarthome.Main              # console demo
```

The console `Main.java` runs six labelled **test scenarios** (TEST 1–6):
uniform device control, single‑action undo, redo, a Facade scene, full‑scene
undo, and scene chaining.

## Graphical UI

A minimalist Swing front‑end lives in `com.smarthome.ui`. It is **a third
client on top of the same pattern core** — it reimplements no logic:

- **Device tiles** – each card holds a custom on/off switch (→ `TurnOn`/`TurnOff`
  commands) and a slider for brightness / temperature (→ `SetBrightness` /
  `SetTemperature` commands, fired once on release so the undo history stays
  clean). The camera card adds a recording switch (→ `SetRecording`).
- **Scene buttons** – `Arrive Home`, `Leave Home`, `Movie Night`, `Good Night`
  call the **Facade**; each scene is one undoable `MacroCommand`.
- **Undo / Redo** – drive the same `SmartHomeController` stacks; buttons
  auto‑disable when there is nothing to undo/redo.
- **Activity panel** – mirrors the program's existing `System.out` output line
  by line, so the GUI and the console show the exact same command stream.

Everything is custom‑painted (rounded cards, soft shadows, animated switches),
so the look is consistent across macOS / Windows / Linux with **zero external
dependencies**. This GUI is itself a talking point for the report: because the
core uses Adapter + Command + Facade, adding a whole new UI required **no change
to any device, adapter, command, or the controller** (Open/Closed Principle).

---

## Project structure

```
src/com/smarthome/
├── Main.java                      # demo / test driver (entry point)
├── devices/                       # vendor SDKs = ADAPTEES (incompatible APIs)
│   ├── PhilipsHueLamp.java        #   switchOn / switchOff / setBrightnessLevel
│   ├── ToshibaAirConditioner.java #   start / stop / changeTemperature
│   └── HikvisionCamera.java       #   powerUp / powerDown / enableRecording
├── adapter/                       # ADAPTER pattern
│   ├── SmartDevice.java           #   common "target" interface
│   ├── Dimmable.java              #   capability interface (ISP)
│   ├── Climate.java               #   capability interface (ISP)
│   ├── Recordable.java            #   capability interface (ISP)
│   ├── LampAdapter.java
│   ├── AirConditionerAdapter.java
│   └── CameraAdapter.java
├── command/                       # COMMAND pattern
│   ├── Command.java               #   execute() + undo() + description()
│   ├── TurnOnCommand.java
│   ├── TurnOffCommand.java
│   ├── SetBrightnessCommand.java
│   ├── SetTemperatureCommand.java
│   ├── SetRecordingCommand.java
│   ├── MacroCommand.java          #   groups commands into a scene (Composite)
│   └── SmartHomeController.java   #   INVOKER: undo/redo stacks
├── facade/
│   └── SmartHomeFacade.java       # FACADE: one method per scene
└── ui/                            # modern minimalist Swing front-end
    ├── SmartHomeApp.java          #   main window (GUI entry point)
    ├── Theme.java                 #   colors, fonts, paint helpers
    ├── Icons.java                 #   hand-drawn vector device icons
    ├── RoundedPanel.java          #   card surface (rounded + soft shadow)
    ├── ToggleSwitch.java          #   custom animated on/off switch
    ├── MiniSlider.java            #   custom slider (commit-on-release)
    ├── FlatButton.java            #   flat rounded button (primary / ghost)
    ├── DeviceCard.java            #   base tile (icon + name + power switch)
    ├── LampCard.java / AcCard.java / CameraCard.java
    └── LogPanel.java              #   live Activity feed (tees System.out)
```

Two entry points: `com.smarthome.ui.SmartHomeApp` (GUI) and
`com.smarthome.Main` (console test driver).

---

## SOLID mapping

- **S**RP – each class has one job (a vendor SDK, an adapter, a single command, the invoker, the facade).
- **O**CP – a new device = new adapter + (optional) new commands; existing code untouched. The invoker never changes.
- **L**SP – every adapter is fully substitutable wherever a `SmartDevice` is expected.
- **I**SP – `Dimmable` / `Climate` / `Recordable` are split so a command depends only on the capability it needs.
- **D**IP – `SmartHomeFacade`, the commands and the controller depend on interfaces, never on the concrete vendor SDKs.

---

## UML (PlantUML source for the report)

### Class diagram

```plantuml
@startuml SmartHome_ClassDiagram

interface SmartDevice {
  +turnOn()
  +turnOff()
  +isOn(): boolean
  +getName(): String
  +status(): String
}
interface Dimmable {
  +getBrightness(): int
  +setBrightness(level: int)
}
interface Climate {
  +getTemperature(): double
  +setTemperature(c: double)
}
interface Recordable {
  +isRecording(): boolean
  +setRecording(on: boolean)
}
SmartDevice <|-- Dimmable
SmartDevice <|-- Climate
SmartDevice <|-- Recordable

class PhilipsHueLamp
class ToshibaAirConditioner
class HikvisionCamera

class LampAdapter
class AirConditionerAdapter
class CameraAdapter
Dimmable <|.. LampAdapter
Climate <|.. AirConditionerAdapter
Recordable <|.. CameraAdapter
LampAdapter o--> PhilipsHueLamp
AirConditionerAdapter o--> ToshibaAirConditioner
CameraAdapter o--> HikvisionCamera

interface Command {
  +execute()
  +undo()
  +description(): String
}
class TurnOnCommand
class TurnOffCommand
class SetBrightnessCommand
class SetTemperatureCommand
class SetRecordingCommand
class MacroCommand
Command <|.. TurnOnCommand
Command <|.. TurnOffCommand
Command <|.. SetBrightnessCommand
Command <|.. SetTemperatureCommand
Command <|.. SetRecordingCommand
Command <|.. MacroCommand
MacroCommand o--> "1..*" Command
TurnOnCommand --> SmartDevice
TurnOffCommand --> SmartDevice
SetBrightnessCommand --> Dimmable
SetTemperatureCommand --> Climate
SetRecordingCommand --> Recordable

class SmartHomeController {
  -undoStack: Deque<Command>
  -redoStack: Deque<Command>
  +submit(c: Command)
  +undoLast()
  +redoLast()
}
SmartHomeController o--> "*" Command

class SmartHomeFacade {
  +arriveHome()
  +leaveHome()
  +movieNight()
  +goodNight()
  +undoLastScene()
}
SmartHomeFacade --> SmartHomeController
SmartHomeFacade --> LampAdapter
SmartHomeFacade --> AirConditionerAdapter
SmartHomeFacade --> CameraAdapter
SmartHomeFacade ..> MacroCommand : creates

class Main
Main ..> SmartHomeFacade
Main ..> SmartHomeController
@enduml
```

### Sequence diagram – `leaveHome()` then undo

```plantuml
@startuml SmartHome_Sequence
actor User
participant Main
participant "home: SmartHomeFacade" as Facade
participant "controller: SmartHomeController" as Ctrl
participant "macro: MacroCommand" as Macro
participant "cmd: TurnOffCommand" as Cmd
participant "lamp: LampAdapter" as Lamp
participant "hue: PhilipsHueLamp" as Hue

User -> Main : main()
Main -> Facade : leaveHome()
Facade -> Macro : new MacroCommand([...])
Facade -> Ctrl : submit(macro)
Ctrl -> Macro : execute()
Macro -> Cmd : execute()
Cmd -> Lamp : turnOff()
Lamp -> Hue : switchOff()
Ctrl -> Ctrl : undoStack.push(macro)

Main -> Facade : undoLastScene()
Facade -> Ctrl : undoLast()
Ctrl -> Macro : undo()
Macro -> Cmd : undo()
Cmd -> Lamp : turnOn()
Lamp -> Hue : switchOn()
@enduml
```

Paste either block into <https://www.plantuml.com/plantuml> to render the
diagram image for the report.
