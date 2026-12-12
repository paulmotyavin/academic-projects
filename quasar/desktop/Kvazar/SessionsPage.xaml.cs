using FireSharp;
using System;
using System.Collections.Generic;
using System.Globalization;
using System.Linq;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;

namespace Kvazar
{
    public partial class SessionsPage : Page // Страница для просмотра, добавления, изменения и удалении информации о сеансе
    {
        FirebaseClient client;
        private List<Sessions> sessionsList;
        private List<Films> filmsList;
        private List<Halls> hallsList;
        private Dictionary<string, Sessions> sessionsData;
        private Dictionary<string, Films> filmsData;
        private Dictionary<string, Halls> hallsData;
        private string isFilled;
        List<SessionsControl> sessionsControls = new List<SessionsControl>();
        public SessionsPage()
        {
            InitializeComponent();
            client = new FirebaseClient(App.config);
            isFilled = "false";
            sessionsControls = new List<SessionsControl>();
            sessionsList = new List<Sessions>();
            hallsList = new List<Halls>();
            filmsList = new List<Films>();
            ProgressBar();
            SessionList.ItemsSource = sessionsControls;

            filmCbx.ItemsSource = filmsList;
            filmCbx.DisplayMemberPath = "name";
            filmCbx.SelectedValuePath = "uid";

            hallCbx.ItemsSource = hallsList;
            hallCbx.DisplayMemberPath = "hall";
            hallCbx.SelectedValuePath = "uid";

        }
        // Получение данных о всех фильмах и залах
        async private Task GetHallsAndFilms()
        {
            hallsData = (await client.GetAsync("Halls")).ResultAs<Dictionary<string, Halls>>();
            foreach (var h in hallsData) hallsList.Add(h.Value);
            filmsData = (await client.GetAsync("Films")).ResultAs<Dictionary<string, Films>>();
            foreach (var f in filmsData) filmsList.Add(f.Value);
        }
        // Получение данных по всем сеансам
        async Task GetDateFromFirebase()
        {
            if (App.IsInternetAvailable())
            {
                sessionsControls.Clear();
                sessionsList.Clear();
                sessionsData = (await client.GetAsync("Sessions")).ResultAs<Dictionary<string, Sessions>>();
                if (sessionsData != null)
                    foreach (var data in sessionsData)
                    {
                        sessionsList.Add(data.Value);
                    }
                if (sessionsList != null)
                    foreach (var s in sessionsList)
                    {
                        // получение фильма конкретного сеанса
                        var film = filmsList.FirstOrDefault(u => u.uid == s.filmUid);
                        // получение зала конкретного сеанса
                        var hall = hallsList.FirstOrDefault(v => v.uid == s.hallUid);

                        if (film != null &&  hall != null)
                        {
                            // Заполнение данных в пользовательский интерфейс сессий
                            SessionsControl sessionsControl = new SessionsControl(s, hall, film);
                            sessionsControl.filmName.Text = film.name;
                            sessionsControl.hallNumber.Text = "Зал №" + hall.number;
                            sessionsControl.Date.Text = s.date.ToString();
                            sessionsControl.Time.Text = s.time.ToString();
                            sessionsControls.Add(sessionsControl);
                        }
                    }
                SessionList.ItemsSource = null;
                SessionList.ItemsSource = sessionsControls;
            }
            else new ConnectionDialog().ShowDialog();

        }
        // Метод отображения загрузки при получении данных из БД
        private async void ProgressBar()
        {
            LottieAnim.Visibility = Visibility.Visible;
            LottieAnim.PlayAnimation();
            if (isFilled == "false" && App.IsInternetAvailable())
            {
                await GetHallsAndFilms();
                isFilled = "true";
            }
                
            await GetDateFromFirebase();
            LottieAnim.StopAnimation();
            LottieAnim.Visibility = Visibility.Hidden;
        }
        // Заполнение данных о сеансе во все поля и выпадающие списки
        private void SessionsList_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            SessionsControl sessionControl = SessionList.SelectedItem as SessionsControl;
            if (sessionControl != null)
            {
                dateTbx.Text = sessionControl.date;
                filmCbx.Text = sessionControl.name;
                hallCbx.Text = sessionControl.number;
                Fill_Time();
            }
        }
        // Событие нажатия на кнопку для добавления данных о сеансе
        private void AddBtn_Click(object sender, RoutedEventArgs e)
        {
            AddAndUpdateData("add");
        }
        // Событие нажатия на кнопку для изменения данных о сеансе
        private void EditBtn_Click(object sender, RoutedEventArgs e)
        {
            if (SessionList.SelectedItem != null)
            {
                AddAndUpdateData("edit");
            }
            else new MessageDialog("Выберите сеанс для изменения").ShowDialog();
        }
        // Событие нажатия на кнопку для удаления сеансов
        private async void DeleteBtn_Click(object sender, RoutedEventArgs e)
        {
            if (SessionList.SelectedItem != null)
            {
                if (App.IsInternetAvailable())
                {
                    SessionsControl sessionControl = SessionList.SelectedItem as SessionsControl;
                    await client.DeleteAsync($"Sessions/{sessionControl.uid}");
                    ProgressBar();
                    ClearFields();

                }
                else new ConnectionDialog().ShowDialog();

            }
            else new MessageDialog("Выберите сеанс для удаления").ShowDialog();
        }
        // Метод по добавлению и изменению данных о сеансе
        private async void AddAndUpdateData(string action)
        {
            if (filmCbx.Text != null && hallCbx.Text != null && dateTbx.Text != null && timeCbx.Text != null)
            {
                if (App.IsInternetAvailable())
                {
                    // если действие изменения, то сессия будет перезаписываться с новым uid
                    if (action == "edit")
                    {
                        SessionsControl sessionControl = SessionList.SelectedItem as SessionsControl;
                        await client.DeleteAsync($"Sessions/{sessionControl.uid}");
                    }

                    string sessionUid = App.sha256(filmCbx.Text + hallCbx.Text + dateTbx.Text + timeCbx.Text);
                    Sessions session = new Sessions
                    {
                        uid = sessionUid,
                        filmUid = filmCbx.SelectedValue.ToString(),
                        hallUid = hallCbx.SelectedValue.ToString(),
                        date = dateTbx.Text,
                        time = timeCbx.Text
                    };
                    await client.SetAsync($"Sessions/{sessionUid}", session);

                    ProgressBar();
                    ClearFields();
                }
                else App.IsInternetAvailable();
            }
            else new MessageDialog("Поля должны быть заполнены").ShowDialog();
        }
        // Метод очистки поля и выпадающих списков
        private void ClearFields()
        {
            filmCbx.Text = null;
            hallCbx.Text = null;
            dateTbx.Text = null;
            timeCbx.Text = null;
        }
        // Вызов метода для расчета времени после выбора фильма
        private void filmCbx_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            Fill_Time();
        }
        // Вызов метода для расчета времени после выбора зала
        private void hallCbx_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            Fill_Time();
        }
        // Вызов метода для расчета времени после выбора даты
        private void dateTbx_SelectedDateChanged(object sender, SelectionChangedEventArgs e)
        {
            Fill_Time();
        }
        // Метод для расчета времени сеанса для конкретного зала
        private async void Fill_Time()
        {
            if (filmCbx.SelectedValue != null && hallCbx.SelectedValue != null && dateTbx.SelectedDate != null)
            {
                // Список всех времен сеансов
                List<string> times = new List<string>() { "09:15", "09:30", "09:45","10:00", "10:15", "10:30", "10:45","11:00", "11:15", "11:30", "11:45",
                                            "12:00", "12:15", "12:30", "12:45", "13:00", "13:15", "13:30", "13:45", "14:00", "14:15", "14:30", "14:45",
                                            "15:00", "15:15", "15:30", "15:45", "16:00", "16:15", "16:30", "16:45", "17:00", "17:15", "17:30", "17:45",
                                            "18:00", "18:15", "18:30", "18:45", "19:00", "19:15", "19:30", "19:45", "20:00", "20:15", "20:30", "20:45",
                                            "21:00", "21:15", "21:30", "21:45", "22:00", "22:15", "22:30", "22:45", "23:00", "23:15", "23:30", "23:45" };

                var sessions = sessionsData.Where(u => u.Value.hallUid == hallCbx.SelectedValue.ToString() && u.Value.date == dateTbx.Text.ToString()).ToList();

                var filmsData = (await client.GetAsync("Films")).ResultAs<Dictionary<string, Films>>().Values;

                if (sessions.Count == 0)
                {
                    // Если в данный день нет ни одного сеанса, то список времени не изменяется и выбирается автоматически самое первое - 9:15
                    string value = "";
                    if (timeCbx.SelectedItem != null)
                    {
                        value = timeCbx.SelectedItem.ToString();
                    }
                    timeCbx.ItemsSource = null;
                    timeCbx.ItemsSource = times;
                    timeCbx.Text = times[0];
                }
                else
                {
                    // Если сеансы в данное время есть, то будет происходить дальнейшее сравнение времени
                    var timesSessions = sessions.Select(t => t.Value.time).ToList();
                    foreach (var session in sessions)
                    {
                        var film = filmsData.FirstOrDefault(f => f.uid == session.Value.filmUid);
                        var selected_film = filmsData.FirstOrDefault(f => f.uid == filmCbx.SelectedValue.ToString());
                        var sessionTime = DateTime.ParseExact(session.Value.time, "HH:mm", CultureInfo.InvariantCulture);
                        var sessionEndTime = sessionTime.AddMinutes(film.duration);
                        var filmTime = sessionTime.AddMinutes(-selected_film.duration);
                        // Удаление всех неподходящих времен, если фильм еще идет, либо длительность фильма не позволяет вставить в промежуток времени
                        times.RemoveAll(t =>
                        {
                            var currentTime = DateTime.ParseExact(t, "HH:mm", CultureInfo.InvariantCulture);
                            return (currentTime >= filmTime && currentTime < sessionEndTime && currentTime > filmTime);
                        });
                    }

                    timeCbx.ItemsSource = null;
                    timeCbx.ItemsSource = times;
                    timeCbx.Text = times[0];
                }
                
            }
        }
    }
}
