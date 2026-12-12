using FireSharp;
using System.Collections.Generic;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;
using System.Text.RegularExpressions;

namespace Kvazar
{
    public partial class EmployeesPage : Page // Страница сотрудников с их просмотром, добавлением, изменением и удалением
    {
        private List<Users> usersList;
        private FirebaseClient client;
        private Dictionary<string, LoginDetails> loginList;
        private Dictionary<string, Users> employeesList;
        public EmployeesPage()
        {
            InitializeComponent();
            client = new FirebaseClient(App.config);
            usersList = new List<Users>();
            EmployeesList.DisplayMemberPath = "person";
            EmployeesList.SelectedValuePath = "uid";
            ProgressBar();
        }

        // метод получения данных с базы данных
        async Task GetDateFromFirebase()
        {
            if (App.IsInternetAvailable())
            {
                usersList.Clear();
                loginList = (await client.GetAsync("LoginDetails")).ResultAs<Dictionary<string, LoginDetails>>();
                employeesList = (await client.GetAsync("Users")).ResultAs<Dictionary<string, Users>>();
                if (employeesList != null && loginList != null)
                    foreach (var e in employeesList)
                    {
                        foreach (var l in loginList)
                        {
                            if (l.Value.uid == e.Value.loginDetailsUid)
                            {   // условие того, что берутся данные сотрудников. а не зрителя
                                if (l.Value.role != "Зритель" && e.Value.uid != "b22a55a4cfe67ddefc440f67acef8770a00b169cef0a066c23467e4904ddc04c")
                                {
                                    e.Value.role = l.Value.role;
                                    usersList.Add(e.Value);
                                }
                            }
                        }
                    }
                EmployeesList.ItemsSource = null;
                EmployeesList.ItemsSource = usersList;
            } else new ConnectionDialog().ShowDialog();
            
        }
        // метод отображения анимации загрузки
        private async void ProgressBar()
        {
            LottieAnim.Visibility = Visibility.Visible;
            LottieAnim.PlayAnimation();
            await GetDateFromFirebase();
            LottieAnim.StopAnimation();
            LottieAnim.Visibility = Visibility.Hidden;
        }
        // метод добавления сотрудника
        private void AddBtn_Click(object sender, RoutedEventArgs e)
        {
            AddAndUpdateData("add");
        }
        // метод изменения сотрудника
        private void EditBtn_Click(object sender, RoutedEventArgs e)
        {
            
            if (EmployeesList.SelectedItem != null)
            {
                AddAndUpdateData("edit");
            }
            else new MessageDialog("Выберите сотрудника для изменения").ShowDialog();
        }
        // метод удаления сотрудника
        private async void DeleteBtn_Click(object sender, RoutedEventArgs e)
        {
            if (EmployeesList.SelectedItem != null)
            {
                if (App.IsInternetAvailable())
                {
                    employeesList.TryGetValue((string)EmployeesList.SelectedValue, out var delUser);
                    await client.DeleteAsync($"Users/{delUser.uid}");
                    await client.DeleteAsync($"LoginDetails/{delUser.loginDetailsUid}");
                    ProgressBar();
                    ClearFields();
                } else new ConnectionDialog().ShowDialog();
                
            }
            else new MessageDialog("Выберите сотрудника для удаления").ShowDialog();
        }
        // метод заполнения всех полей по нажатию на лист сотрудников
        private void EmployeesList_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            if (EmployeesList.SelectedItem != null)
            {
                Users employee = (Users)EmployeesList.SelectedItem;
                loginList.TryGetValue(employee.loginDetailsUid, out var loginDetails);
                SurnameTbx.Text = employee.surname;
                NameTbx.Text = employee.name;
                emailTbx.Text = employee.email;
                phoneTbx.Text = employee.phone;
                loginTbx.Text = loginDetails.login;
                passwordTbx.Text = loginDetails.password;
                birthDate.Text = employee.dateBirth;
                roleCbx.Text = employee.role;
            }
        }
        // метод добавление или изменение данных о сотрудниках
        private async void AddAndUpdateData(string action)
        {
            if (SurnameTbx.Text != null && NameTbx.Text != null && birthDate.Text != null && phoneTbx.Text != null && emailTbx.Text != null && loginTbx.Text != null && passwordTbx.Text != null && roleCbx.SelectedItem != null)
            {
                int validation = 0;
                string surnameP = @"^[А-Я][а-я]{1,25}$"; // проврека валидации каждого поля
                if (Regex.IsMatch(SurnameTbx.Text, surnameP)) validation++;
                else new MessageDialog("Неверный формат фамилии").ShowDialog();
                if (Regex.IsMatch(NameTbx.Text, surnameP)) validation++;
                else new MessageDialog("Неверный формат имени").ShowDialog();
                string phoneP = @"^(7|8)?\d{10}$";
                if (Regex.IsMatch(phoneTbx.Text, phoneP)) validation++;
                else new MessageDialog("Неверный формат телефона").ShowDialog();
                string emailP = @"^([\w\.\-]+)@([\w\-]+)((\.(\w){2,3})+)$";
                if (Regex.IsMatch(emailTbx.Text, emailP)) validation++;
                else new MessageDialog("Неверный формат почты").ShowDialog();
                string passwordP = @"^(?=.*[A-Za-z])(?=.*\d).{4,}$";
                if (Regex.IsMatch(passwordTbx.Text, passwordP)) validation++;
                else new MessageDialog("Неверный формат пароля").ShowDialog();
                string loginP = @"^[a-zA-Z0-9]{4,}$";
                if (Regex.IsMatch(loginTbx.Text, loginP))
                {
                    foreach (var data in loginList.Values)
                    {
                        if (data.login == loginTbx.Text && action != "edit")
                        {
                            new MessageDialog("Данный логин занят другим пользователем!").ShowDialog();
                            validation++;
                            break;
                        }
                    }
                    validation++;
                }
                else new MessageDialog("Неверный формат логина").ShowDialog();
                if (validation == 6) // если валидация верна, то переход к бд
                {
                    if (App.IsInternetAvailable())
                    {
                        int settings = 0;
                        if (action == "edit")
                        {   // при изменении удаляются две записи, так как uid тех или иных записей поменяются, чтобы не было ошибок
                            employeesList.TryGetValue((string)EmployeesList.SelectedValue, out var editUser);
                            if (Properties.Settings.Default.loginUid == editUser.loginDetailsUid) settings = 1;
                            await client.DeleteAsync($"Users/{editUser.uid}");
                            await client.DeleteAsync($"LoginDetails/{editUser.loginDetailsUid}");
                        }
                        string logUid = App.sha256(loginTbx.Text + App.sha256(passwordTbx.Text));
                        if (settings == 1)
                        {
                            Properties.Settings.Default.loginUid = logUid;
                            Properties.Settings.Default.Save();
                        }
                        LoginDetails loginDetails = new LoginDetails { uid = logUid, login = loginTbx.Text, password = App.sha256(passwordTbx.Text), role = (string)((ComboBoxItem)roleCbx.SelectedItem).Content };
                        await client.SetAsync($"LoginDetails/{logUid}", loginDetails);
                        string userUid = App.sha256(SurnameTbx.Text + NameTbx.Text + loginTbx.Text);
                        Users users = new Users { uid = userUid, surname = SurnameTbx.Text, name = NameTbx.Text, dateBirth = birthDate.Text, email = emailTbx.Text, phone = phoneTbx.Text, loginDetailsUid = logUid };
                        await client.SetAsync($"Users/{userUid}", users);
                        // вызов метода загрузки
                        ProgressBar();
                        // очищаем поля после подгрузки информации
                        ClearFields();
                    }
                    else App.IsInternetAvailable();
                }
            }
            else new MessageDialog("Поля должны быть заполнены").ShowDialog();
        }
        // метод очистки всех полей
        private void ClearFields()
        {
            SurnameTbx.Text = null;
            NameTbx.Text = null;
            emailTbx.Text = null;
            phoneTbx.Text = null;
            loginTbx.Text = null;
            passwordTbx.Text = null;
            birthDate.Text = null;
            roleCbx.Text = null;
        }
    }
}
