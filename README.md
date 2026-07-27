# Campus Resource Booking System

A modern, professional campus resource booking application built with Java Swing. Features a sleek dark-themed UI with smooth animations, real-time availability preview, and role-based access control.

## Features

### User Features
- **Browse & Book Resources** - Search and book rooms, labs, and equipment
- **Real-time Availability** - Live preview of booking conflicts before submission
- **Bikram Sambat Calendar Support** - Nepali calendar integration for date entry
- **Booking Management** - View and cancel your own bookings
- **Role-based Access** - Different permissions for Students, Staff, and Admins

### Admin Features
- **Booking Approval** - Approve or reject booking requests
- **Resource Management** - Add, remove, and manage resources
- **User Management** - Create and manage user accounts
- **System Logs** - View all system activities and changes
- **Auto Conflict Resolution** - Automatically rejects conflicting pending bookings

### UI/UX Features
- **Modern Dark Theme** - Professional gradient backgrounds and card UI
- **Smooth Animations** - Fade-in/fade-out transitions and feedback effects
- **Custom Components** - Styled buttons, tables, and input fields
- **Toast Notifications** - Non-intrusive feedback messages
- **Responsive Design** - Works on different screen sizes

### New in v2.0 (Latest Update)
- **User Signup** - Self-registration functionality for new users
- **Report Generator** - Generate system activity reports
- **Enhanced Authentication** - Separate `AuthenticationManager` for improved security
- **Resource Type Expansion** - Added `EventSpace` and `LabEquipment` types
- **UI Enhancements** - Modernized `DashboardCard`, `ToastNotification`, and `ModernTabbedPane` components
- **CSV Export** - Support for exporting data to CSV format
- **System Logs** - Centralized activity logging system

## Installation & Setup

### Prerequisites
- Java 11 or higher
- No external dependencies required (uses standard Java Swing)

### Running the Application

#### Method 1: From Compiled Classes
```bash
cd /home/sid/java_project/javafiles
java com.campus.booking.Main
```

#### Method 2: From Source
```bash
cd /home/sid/java_project/javafiles
javac -d . com/campus/booking/gui/components/*.java com/campus/booking/gui/*.java com/campus/booking/*.java com/campus/booking/manager/*.java com/campus/booking/model/*.java com/campus/booking/persistence/*.java com/campus/booking/util/*.java com/campus/booking/exception/*.java
java com.campus.booking.Main
```

### Data Storage
The application uses flat files for persistence:
- `data/users.dat` - User accounts
- `data/resources.dat` - Available resources
- `data/bookings.dat` - Booking records (NEW)
- `data/activity.log` - System activity logs
- `data/users.csv` - User data export (NEW)
- `data/resources.csv` - Resource data export (NEW)
- `data/system_logs.txt` - System activity log (NEW)

## Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Staff | staff1 | staff123 |
| Student | student1 | student123 |

## Resource Types
- **Study Room** - Small rooms for group study
- **Lecture Hall** - Large halls for lectures
- **Computer Lab** - Rooms with computers
- **Event Space** - Flexible event venues (NEW)
- **Lab Equipment** - Portable equipment kits (NEW)
- **Projector Kit** - Portable equipment

## Booking Rules
- Maximum duration: 24 hours
- Overlapping bookings require admin override
- Pending bookings auto-rejected if they conflict with approved bookings

## Project Structure
```
javafiles/
├── com/campus/booking/
│   ├── gui/                    # GUI components
│   │   ├── components/         # Reusable UI components
│   │   │   ├── DashboardCard.java
│   │   │   ├── ModernTabbedPane.java
│   │   │   ├── ModernTable.java
│   │   │   ├── StatusBadgeRenderer.java
│   │   │   └── ToastNotification.java
│   │   ├── LoginFrame.java     # Login screen
│   │   ├── SignupFrame.java    # User registration (NEW)
│   │   └── MainFrame.java      # Main application window
│   ├── manager/                # Business logic managers
│   │   ├── AuthenticationManager.java (renamed from UserManager)
│   │   ├── BookingManager.java
│   │   ├── ReportGenerator.java (NEW)
│   │   └── ResourceManager.java
│   ├── model/                  # Domain models
│   │   ├── EventSpace.java (NEW)
│   │   ├── LabEquipment.java (NEW)
│   │   ├── StudyRoom.java (NEW)
│   │   ├── Admin.java
│   │   ├── Staff.java
│   │   ├── Student.java
│   │   ├── Booking.java
│   │   ├── Resource.java
│   │   ├── User.java
│   │   └── Permissions.java
│   ├── persistence/            # File-based persistence
│   │   └── FileManager.java
│   ├── util/                   # Utilities (Bikram Sambat date)
│   ├── exception/              # Custom exceptions
│   │   ├── InvalidBookingDurationException.java
│   │   ├── ResourceUnavailableException.java
│   │   └── UnauthorizedAccessException.java
│   ├── AppContext.java         # Application singleton
│   └── Main.java               # Entry point
├── data/                       # Data storage directory
│   ├── users.dat
│   ├── resources.dat
│   ├── bookings.dat
│   ├── activity.log
│   ├── users.csv
│   ├── resources.csv
│   └── system_logs.txt
└── *.jar                       # External libraries (e.g., commons-lang3, opencsv)
```

## Technologies
- Java 11
- Swing (AWT)
- Local file storage (no database required)
- Apache Commons Lang 3.12.0 (NEW)
- OpenCSV 5.7.2 (NEW)

## Changelog

### v2.0 (2026-07-27) - UI & System Upgrade
- Removed `CaptureScreenshots.java` utility
- Renamed `UserManager.java` to `AuthenticationManager.java`
- Added `SignupFrame.java` for user registration
- Added `ReportGenerator.java` for system reports
- Added `EventSpace.java`, `LabEquipment.java`, `StudyRoom.java` resource types
- Added CSV data export functionality
- Added `system_logs.txt` for centralized logging
- Added `commons-lang3-3.12.0.jar` and `opencsv-5.7.2.jar` dependencies

### v1.1 (2026-07-25) - Improved UI & Efficiency
- Added `UIUtils.java` with enhanced UI utilities
- Added `ModernTabbedPane.java`, `ModernTable.java`, `StatusBadgeRenderer.java`, `ToastNotification.java`
- Enhanced `DashboardCard.java` component
- Major UI overhaul with improved theming

### v1.0 (Initial) - Initial Release
- Basic booking system functionality
- Role-based access control
- Bikram Sambat calendar integration

## License
This project is for educational use.
