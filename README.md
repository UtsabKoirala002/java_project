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
- `data/bookings.dat` - Booking records
- `data/activity.log` - System activity logs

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
│   │   ├── LoginFrame.java     # Login screen
│   │   └── MainFrame.java      # Main application window
│   ├── manager/                # Business logic managers
│   ├── model/                  # Domain models
│   ├── persistence/            # File-based persistence
│   ├── util/                   # Utilities (Bikram Sambat date)
│   ├── exception/              # Custom exceptions
│   ├── AppContext.java         # Application singleton
│   └── Main.java               # Entry point
├── data/                       # Data storage directory
└── *.java                      # Main application files
```

## Technologies
- Java 11
- Swing (AWT)
- Local file storage (no database required)

## License
This project is for educational use.
