<!--
  ╔══════════════════════════════════════════════════════════╗
  ║  Salve, curious wanderer.                                ║
  ║  You found the hidden archive. Few readers look here.    ║
  ║  "Scripta manent, verba volant" - spoken words fly away, ║
  ║  written records remain. That's the whole idea.          ║
  ╚══════════════════════════════════════════════════════════╝
-->

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:3b2a14,50:8c6a2f,100:d4af37&height=200&section=header&text=TABULARIUM&fontSize=64&fontColor=fff8e1&fontAlignY=38&desc=A%20Visual%20Database%20Simulator&descSize=20&descAlignY=60" alt="Tabularium banner" />

<a href="https://git.io/typing-svg">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&pause=1200&color=D4AF37&center=true&vCenter=true&width=520&lines=Where+data+becomes+a+living+archive.;Records.+Quantities.+Order.;Built+with+Java+%26+JavaFX.;Scripta+manent%2C+verba+volant." alt="Typing animation" />
</a>

<br/>

![Java](https://img.shields.io/badge/Java-25-b07219?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-OpenJFX-3b82c4?style=for-the-badge&logo=java&logoColor=white)
![Eclipse](https://img.shields.io/badge/Eclipse-IDE-2c2255?style=for-the-badge&logo=eclipseide&logoColor=white)
![Status](https://img.shields.io/badge/status-under%20construction-d4af37?style=for-the-badge)

<br/>

*Inspired by the Tabularium of ancient Rome, the public archive where the Republic kept its records.*
*This one keeps yours, and lets you watch it work.*

</div>

---

## What is Tabularium?

Databases are usually invisible: rows in a file, queries in a terminal. **Tabularium makes them visible.**

It's a desktop **visual database simulator** that shows how data is organized, stored, and managed through an interactive graphical interface. Instead of just reading about records and quantities, you can see and interact with them.

```text
   ┌───────────────────────────────────────────────┐
   │   T A B U L A R I U M                         │
   │  ─────────────────────────────────────────    │
   │   ID    │  Item        │  Qty    │  Status    │
   │  ───────┼──────────────┼─────────┼──────────  │
   │   001   │  Scroll      │   42    │  ●         │
   │   002   │  Wax Tablet  │   17    │  ●         │
   │   003   │  Papyrus     │    0    │  ○         │
   └───────────────────────────────────────────────┘
        (illustrative concept, not a screenshot)
```

---

## 2 Two Goals, One Project

| | Goal | What it means |
|:-:|---|---|
| 🛠️ | **Practical Application** | A visual environment for representing and managing database-related information, including records and quantity tracking. |
| 📚 | **Learning Experience** | A hands-on exploration of JavaFX: layouts, components, event handling, window management, and visual customization. |

---

##  Tech Stack

| Technology | Role |
|---|---|
| ☕ **Java** | Core programming language |
| 🎨 **JavaFX** | GUI and visual components |
| 🌑 **Eclipse IDE** | Development environment |

---

## Project Structure

The project currently lives in a single package:

```java
package systeminteg;
```

As it grows, expect the code to split into clearer layers:

```mermaid
flowchart LR
    A[🖥️ UI / Views] --> B[⚙️ Application Logic]
    B --> C[📦 Data Models]
    B --> D[🧩 Utilities]
    style A fill:#d4af37,stroke:#3b2a14,color:#000
    style B fill:#8c6a2f,stroke:#3b2a14,color:#fff
    style C fill:#3b2a14,stroke:#d4af37,color:#fff
    style D fill:#3b2a14,stroke:#d4af37,color:#fff
```

> 💡 Additional packages may be introduced as development progresses to separate application logic, data models, utilities, and visual components.

---

## Documentation & Resources

<table>
  <tr>
    <td align="center"><a href="https://docs.oracle.com/en/java/"><b>☕ Java Docs</b></a></td>
    <td align="center"><a href="https://www.oracle.com/asean/java/technologies/javase/25-relnote-issues.html"><b>📝 Java 25 Release Notes</b></a></td>
    <td align="center"><a href="https://openjfx.io/"><b>🎨 OpenJFX</b></a></td>
    <td align="center"><a href="https://www.eclipse.org/"><b>🌑 Eclipse IDE</b></a></td>
  </tr>
</table>

---

## Project Status

> [!WARNING]
> **Currently under development.** Expect rough edges, moving parts, and the occasional unfinished scroll.

<details>
<summary><b>🔍 Peek at the build progress</b></summary>

<br/>

- [x] Project initialized in Eclipse with JavaFX
- [x] Base package (`systeminteg`) set up
- [ ] Core record and quantity views
- [ ] Interactive add / edit / remove actions
- [ ] Visual polish and theming
- [ ] Further package separation (models, utils, views)

*Edit this checklist to match your real progress.*

</details>

<details>
<summary><b> A secret from the archive</b></summary>

<br/>

The Roman **Tabularium** stood on the Capitoline Hill, overlooking the Forum. It stored laws, treaties, and public records, which makes it one of history's earliest "databases."

> *Tabularium: where the Republic kept its memory.*

Now you know why this project has its name. ⚖️

</details>

---

<div align="center">

**S · P · Q · R**
*Senatus Populusque Rōmānus, and one very organized database.*

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:d4af37,50:8c6a2f,100:3b2a14&height=100&section=footer" alt="footer wave" />

</div>
