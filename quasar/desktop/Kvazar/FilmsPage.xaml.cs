using FireSharp;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media.Imaging;

namespace Kvazar
{

    public partial class FilmsPage : Page // Страница с просмотром, добавлением, изменением и удалением фильмов
    {
        FirebaseClient client;
        private List<Films> filmsList;
        private Dictionary<string, Films> filmsData;
        List<FilmsControl> filmsControls = new List<FilmsControl>();
        public FilmsPage()
        {
            InitializeComponent();
            client = new FirebaseClient(App.config);
            filmsList = new List<Films>();
            ProgressBar();
            filmsControls = new List<FilmsControl>();
            FilmsList.ItemsSource = filmsControls;
        }
        // Метод по заполнению всех полей по нажатию на определенный фильм
        private void FilmsList_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            FilmsControl filmControl = FilmsList.SelectedItem as FilmsControl;
            if (filmControl != null)
            {
                nameTbx.Text = filmControl.name;
                descriptionTbx.Text = filmControl.description;
                genreCbx.Text = filmControl.genre;
                posterTbx.Text = filmControl.poster;
                durationTbx.Text = filmControl.duration.ToString();
                ageLimitCbx.Text = filmControl.ageLimit;
                trailerTbx.Text = filmControl.trailer;
            }
        }
        // Метод получения данных и его заполнение в лист с помощью пользовательского интерфейса фильмов
        async Task GetDateFromFirebase()
        {
            if (App.IsInternetAvailable())
            {
                filmsControls.Clear();
                filmsList.Clear();
                filmsData = (await client.GetAsync("Films")).ResultAs<Dictionary<string, Films>>();
                if (filmsData != null)
                    foreach (var f in filmsData)
                    {
                        filmsList.Add(f.Value);
                    }
                if (filmsList != null)
                    foreach (var f in filmsList)
                    {
                        FilmsControl filmsControl = new FilmsControl(f);
                        filmsControl.NameTb.Text = f.name;
                        filmsControl.posterImg.Source = new BitmapImage(new Uri(f.poster));
                        filmsControls.Add(filmsControl);
                    }
                FilmsList.ItemsSource = null;
                FilmsList.ItemsSource = filmsControls;
            }
            else new ConnectionDialog().ShowDialog();

        }
        // метод отображения загрузки во время получения и заполнения данных
        private async void ProgressBar()
        {
            LottieAnim.Visibility = Visibility.Visible;
            LottieAnim.PlayAnimation();
            await GetDateFromFirebase();
            LottieAnim.StopAnimation();
            LottieAnim.Visibility = Visibility.Hidden;
            
        }
        // Событие по удалению данных о фильме
        private async void DeleteBtn_Click(object sender, RoutedEventArgs e)
        {
            if (FilmsList.SelectedItem != null)
            {
                if (App.IsInternetAvailable())
                {
                    FilmsControl filmControl = FilmsList.SelectedItem as FilmsControl;
                    var sessionsData = (await client.GetAsync("Sessions")).ResultAs<Dictionary<string, Sessions>>();
                    var sessions = sessionsData.Where(u => u.Value.filmUid == filmControl.uid).ToList();
                    if (sessions != null) // если есть сеансы с удаляемым фильмом, то они удаляются
                        foreach( var session in sessions)
                            await client.DeleteAsync($"Sessions/{session.Value.uid}");
                    await client.DeleteAsync($"Films/{filmControl.uid}");
                    ProgressBar();
                    ClearFields();
                }
                else new ConnectionDialog().ShowDialog();

            }
            else new MessageDialog("Выберите фильм для удаления").ShowDialog();
        }
        // Событие по изменению данных о фильме
        private void EditBtn_Click(object sender, RoutedEventArgs e)
        {
            if (FilmsList.SelectedItem != null)
            {
                AddAndUpdateData("edit");
            }
            else new MessageDialog("Выберите фильм для изменения").ShowDialog();
        }
        // Событие по добавлению данных о фильме
        private void AddBtn_Click(object sender, RoutedEventArgs e)
        {
            AddAndUpdateData("add");
        }
        // Метод добавления и изменения данных
        private async void AddAndUpdateData(string action)
        {
            if (nameTbx.Text != null && descriptionTbx.Text != null && genreCbx.Text != null && durationTbx.Text != null && ageLimitCbx.Text != null && trailerTbx.Text != null && posterTbx.Text != null)
            {
                // Проверка валидации каждого поля
                int validation = 0;
                string nameP = @"^[А-ЯЁ][А-ЯЁа-яё0-9 :,!\.-—-]{2,}$";
                if (Regex.IsMatch(nameTbx.Text, nameP)) validation++;
                else new MessageDialog("Неверный формат названия").ShowDialog();
                string descriptionP = @"^[А-ЯЁ][А-ЯЁа-яё0-9 :,!\.-—-]{20,}$";
                if (Regex.IsMatch(descriptionTbx.Text, descriptionP)) validation++;
                else new MessageDialog("Неверный формат описания").ShowDialog();
                string durationP = @"^[1-9][0-9]{1,}$";
                if (Regex.IsMatch(durationTbx.Text, durationP)) validation++;
                else new MessageDialog("Неверный формат продолжительности").ShowDialog();
                string linkP = @"^http(s)?://([\w-]+.)+[\w-]+(/[\w- ./?%&=])?$";
                if (Regex.IsMatch(trailerTbx.Text, linkP)) validation++;
                else new MessageDialog("Неверный формат трейлера").ShowDialog();
                if (Regex.IsMatch(posterTbx.Text, linkP)) validation++;
                else new MessageDialog("Неверный формат постера").ShowDialog();
                int isCompleted = 0;
                foreach (ComboBoxItem item in genreCbx.Items)
                {
                    if (item.Content.ToString() == genreCbx.Text.ToString())
                    {
                        validation++;
                        isCompleted = 1;
                        break;
                    }
                }
                if (isCompleted == 0) new MessageDialog("Неверный формат жанра").ShowDialog();
                validation++;
                if (validation == 7) // Если валидация соответствует, то выполняется работа с БД
                {
                    if (App.IsInternetAvailable())
                    {
                        var session = new Sessions();
                        // при изменении данных удаляются записи сеанса и фильма для избежания последующих конфликтов
                        if (action == "edit")
                        {
                            FilmsControl filmControl = FilmsList.SelectedItem as FilmsControl;
                            var sessions = (await client.GetAsync("Sessions")).ResultAs<Dictionary<string, Sessions>>();
                            session = sessions.FirstOrDefault(u => u.Value.filmUid == filmControl.uid).Value;

                            await client.DeleteAsync($"Films/{filmControl.uid}");
                        }
                        
                        string filmUid = App.sha256(nameTbx.Text + durationTbx.Text + descriptionTbx.Text);
                        Films film = new Films { uid = filmUid, name = nameTbx.Text, description = descriptionTbx.Text,
                            genre = genreCbx.Text, poster = posterTbx.Text, duration = Convert.ToInt32(durationTbx.Text), ageLimit = ageLimitCbx.Text, trailer = trailerTbx.Text };
                        await client.SetAsync($"Films/{filmUid}", film);
                        if (action == "edit")
                        {
                            if (session != null)
                            {
                                session.filmUid = filmUid;
                                await client.SetAsync($"Sessions/{session.uid}", session);
                            }
                        }
                        // вызов методов по получению данных и очистки всех полей
                        ProgressBar();

                        ClearFields();
                    }
                    else App.IsInternetAvailable();
                }
            }
            else new MessageDialog("Поля должны быть заполнены").ShowDialog();
        }
        // Метод по очистке текстовых полей и выпадающих списков
        private void ClearFields()
        {
            nameTbx.Text = null;
            descriptionTbx.Text = null;
            genreCbx.Text = null;
            posterTbx.Text = null;
            durationTbx.Text = null;
            ageLimitCbx.Text = null;
            trailerTbx.Text = null;
        }
    }
}
