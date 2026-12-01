Wellness Tracker features

Health tracking
    - Step tracking: 
        - Initially just implement user input for steps walked per day, with plans to integrate with wearable devices for automatic tracking in the future.
        - User can set goals for # of steps walked per day
    - Sleep tracking: 
        - Initially just implement user input for hours slept, with plans to integrate with wearable devices for automatic tracking in the future.
        - User inputs exact time range they were alseep per night
        - User also inputs goals for bedtime / wake time
        - "Sleep Consistency" is generated as a score from 0-10
            - Results are an average calculation of the % (multiplied by 10) of days where either the user woke up or went to bed within an hour of their target sleep/wake times
            - User can see their sleep consistency per-day on a heatmap, with different colors corresponding to whether they woke up on time, went to bed on time, or both
    - Stress tracking: initially just implement user input for subjective stress rating from 1-10, integrate with wearable devices for automatic tracking in the future.
    - Calorie tracking: 
        - Initially just implement user input for calories consumed, with plans to integrate with apps such as MyFitnessPal for automatic tracking in the future.
        - User can set goals for calories consumed per day
    - Exercise tracking: 
        - Initially just implement user input for time exercised in categories such as "Weight Training", "Cardio", and "Outdoor Activity"; integrate with wearable devices for automatic tracking in the future.
        - User can add a goal for minimum time exercised per day, as well as number of days with logged exercise per week
    - Screen-time tracking: 
        - Initially just implement user input for total screen time per day as well as per-app (optional), integrate with Android Digital Wellbeing stats for automatic tracking in the future.
        - User can set total maximum screen time goal
    - Weight tracking: 
        - Initially implement user input for their weight, integrate with digital scale apps like VySync in the future.
        - Add goals for target weight, desired weight loss rate (lbs) per week, target completion date, as well as tracking for starting weight/date
        - User can switch modes to Body Fat % tracking instead of total weight, using same goal setup as above
        - User can upload "Progress Photos" to visually track their fitness
        - Reminds user to log/upload on Saturday morning each week
    - Activity should be viewable in a simplified per-category "heatmap" calendar, with days containing user logs colored in and days without logs not colored
    - Users can track each category over time using a line chart visual (user selects which tracker to display in a drop-down menu), where each data point in the line chart is clickable and takes them to that day's log for steps, sleep, stress, etc.
    - Should show per-category insights for things like "Average caloric intake increased this week from x -> y ", "Time spent exercising decreased, remember to hit your target of x min. exercised per day!", "0.5lbs lost this week, x weeks to reach target" (calculated by average weekly change in weight/body fat %), "High stress level was high on Monday, with xhrs of screentime, try to put more of that time towards exercise goals"
    - Certain insights should be triggered when tracking thresholds are met, e.g.: "Average sleep below 6 hours -> try putting your phone away and get in bed x hours before bedtime x", "No exercise data logged this week -> remember to log at least x min./hrs per day!", etc.

Productivity tracking: 
    - Add common categories for things like work, studying, or chores
    - Should be able to start/stop timers, adjust time spent for each category manually, and add time entries as needed
    - Users can track each category over time using a bar chart visual (user selects which tracker to display in a drop-down menu), where each data point in the bar chart is clickable and takes them to that day's log for their productivity trackers
    - Activity should be viewable in a per-category "heatmap" calendar, with days that have higher tracked hours intensifying in color
    - Should show per-category insights for things like "7-day average time tracked", "Average time tracked per work day", "Most productive day" (on average), "Least productive day" (on average), "Most productive time"
    - Certain insights should be triggered when tracking thresholds are met, e.g.: "Average sleep below 6 hours -> try putting your phone away and get in bed x hours before bedtime x", "No exercise data logged this week -> remember to log at least x min./hrs per day!", etc.

App Structure
    - Runs as a webapp, uses a virtual environment to install dependencies
    - Launched via python script, should be accessible across a local network
    - Uses suitable software stack to manage user database and frontend for webapp UI
    - Requires per-user authentication upon initial login
        - User can "Register" from login page (if they haven't already done so), inputting their desired username, passwords, and guide them to set their goals for each category

UI/UX
    - Should have a clean, cohesive interface that wouldn't look out of place in the Apple software ecosystem
    - UI elements should be interactable, buttons should visually react when clicked, data points in charts should be clickable/highlightable
    - Should be able to display and adjust UI elements for either desktop or mobile devices, supports either mouse clicks or touch inputs for navigation