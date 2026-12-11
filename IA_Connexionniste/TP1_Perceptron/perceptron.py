import matplotlib.pyplot as plt
import numpy as np


def initPLT():
    """Initialisation des composants de MatPlotLib"""

    plt.figure(figsize=(20, 12, 'cm'))

    plt.xlabel('x1')
    plt.ylabel('x2')

    plt.xlim(0, 5.0)
    plt.ylim(0, 5.0)

    plt.grid(alpha=0.5, linewidth = 1)


def readDataset(filename):
    """Lit un dataset CSV dont chaque ligne est [t, x1, x2]
    et le renvoie sous forme de tableau NumPy (n, 3)."""
    
    return np.loadtxt(filename, delimiter=',', comments='#')


def displayDataset(dataset, model=None):
    """Affiche le dataset passé en paramètre dans le graphique MatPlotLib actuel"""
        
    if (model is None): 
        for t, x1, x2 in dataset:
            color = 'red' if int(t) == 1 else 'green'
            plt.scatter(x1, x2, marker='o', color=color)
    else:
        for t, x1, x2 in dataset:
            
            color = 'gray'

            # Calcul de la prédiction
            p = y(model, (x1, x2))
            
            if t == 1:
                if p == 1:
                    color = 'red'
                elif p == 0:
                    color = 'magenta'
                else:
                    color = 'black'
            elif t == 0:
                if p == 0:
                    color = 'green'
                elif p == 1:
                    color = 'cyan'
                else:
                    color = 'black'
                    
            plt.scatter(x1, x2, marker='o', color=color)


def displayFrontier(model):
    """Affiche la frontière de décision du perceptron sous forme d'une droite.
       La frontière est l'ensemble des points où z = 0, soit : w1*x1 + w2*x2 + b = 0
    """

    w1, w2, b = model

    # On récupère les bornes actuelles de l'axe des abscisses
    x1_min, x1_max = plt.xlim()

    x2_min, x2_max = plt.ylim()


    if w2 != 0:
        # Cas général : x2 = -(w1*x1 + b) / w2
        plt.plot([x1_min, x1_max], [-(w1 * x1_min + b) / w2, -(w1 * x1_max + b) / w2], color='orange', linewidth=2)
    else:
        if w1 != 0:
            # Cas particulier : droite verticale x1 = -b / w1
            plt.plot([-b/w1, -b/w1],[x2_min, x2_max], color='orange', linewidth=2)


def displayError(e):
    """
    Affiche la valeur d'erreur dans le coin superieur gauche du graphique
    
    :param e: la valeur d'erreur a afficher
    """
    x_min, x_max = plt.xlim()
    y_min, y_max = plt.ylim()
    
    plt.text(x_min+0.05, y_max-0.3, f"Error: {e:5.2f}", fontsize=9, color='black')

def z(model, features):
    """Calcule la valeur de la fonction d'agregation pour le modele 
    et le vecteur de caracteristiques (features) donne"""
    
    w = model[:-1]   # les n poids
    b = model[-1]    # le biais
    return np.dot(w, features) + b


def phi(z):
    """Calcule la valeur de la fonction d'activation heaviside pour la valeur agregee z"""
 
    # return 1 if z >= 0 else 0
    # On remplace la heavyside (rosenblatt) par sigmoide
    temp = 1/(1+np.exp(-z))
    return 1 if temp >= 0.5 else 0  


def phi_sig(z):
    return 1/(1+np.exp(-z))

# derivee de la fonction d activation = derivée de la sigmoide
# dL/dw_i = dL/dphi * dphi/dz * dz/dw_i
# donc dphi/dz = phi(z) * (1 - phi(z))

# au final on a grad f = 1/m * somme allant de k=1 a m : (phi - t(k))x_i(k)

def phi_derivative(z):
    """Calcule la valeur de la derivee de la fonction d'activation sigmoide pour la valeur agregee z"""
    phi_z = phi_sig(z)
    return phi_z * (1 - phi_z)








def y(model, features):
    """Calcule la valeur prediction pour le modele et les features passes en parametre"""
 
    return phi(z(model, features))
    

def error(model, dataset):
    """
    Calcul l'erreur d'un modele d'apprentissage par rapport a un jeu de donnees
    :param model: le modele pour lequel calculer l'erreur
    :param dataset: le jeux de donnees sur lequel l'erreur est calculee
    :return: l'erreur du modele par rapport au jeux de donnees
    """
    
    e = 0
    for k in range(0,dataset.shape[0]):
        e = e + np.absolute(dataset[k][0] - y(model, dataset[k][1:]))
        
    return e


def init(model):
    if (model is None): 
        return
    else:
        for i in range(0,model.shape[0]):
            model[i] = 0


def epoch(model, dataset, alpha):
    for k in range(0,dataset.shape[0]):
        pred = y(model, dataset[k][1:])
        
        if dataset[k][0] != pred:
            
            # Mise a jour des wi (n premiers elements du vecteur de parametres)
            for i in range(0,model.shape[0]-1):
                model[i] = model[i] + alpha*(dataset[k][0]-pred)*dataset[k][i+1]        

            # Mise a jour de b (dernier element du vecteur de parametres)
            model[model.shape[0]-1] = model[model.shape[0]-1] + alpha*(dataset[k][0]-pred)       


# Exercice 18 - 1/2 - train
def train(model, dataset, alpha=1.0, error_min=0, epochs_max=-1):
    """
    Entraine le modele donne en parametre sur le jeu de donnees fourni.
    :param model: Le modele a entrainer
    :param dataset: Le jeux de donnees d'entrainement
    :param alpha: Le taux d'apprentissage
    :param error_min: L'erreur minimale indiquant que l'apprentissage est acceptable
    :param epochs: Le nombre maximum d'epochs autorisé
    """
    
    init(model)
    
    e = error(model, dataset);
    
    epochs = 0
    
    while e >= error_min and (epochs == -1 or epochs < epochs_max):
        epoch(model, dataset, alpha)
        e = error(model, dataset);
        epochs = epochs + 1
    
    return e, epochs;


def main():
    """Point d'entree du programme"""
    
    initPLT()     # Initialisation de MatPlotLib

    model = np.array([-0.5, 1.2, -1.35], dtype=float)

    dataset = readDataset('dataset-nl.csv')
    
    # Exercice 18 - 2/2 - appel a train
    terror, tepochs = train(model=model, dataset=dataset, alpha=1.0, epochs_max=100)
    
    e = error(model=model, dataset=dataset)
    
    print("Model")
    print(f"  w1: {model[0]:9.6f}")
    print(f"  w2: {model[1]:9.6f}")
    print(f"   b: {model[2]:9.6f}")
    print("")
    
    print("Train")
    print(f"  error : {terror:9.6f}")
    print(f"  epochs: {tepochs}")
    print("")
    
    print("Dataset")
    print("  Dimension: "+str(dataset.shape[1]))
    print("  Size     : "+str(dataset.shape[0]))
    print("  Samples  : ")
    
    for k in range(0,dataset.shape[0]):
        t = dataset[k][0]
        x1 = dataset[k][1]
        x2 = dataset[k][2]
        print(f"    {k:3d}: {int(t)} - ({x1}, {x2}) - z={z(model, (x1, x2)):9.6f} - \u03c6={phi(z(model, (x1, x2)))} - y={y(model, dataset[k][1:])}")

    print(f"  Error: {e}")

    displayDataset(dataset, model) 
    displayFrontier(model)
    displayError(e)

    plt.savefig('ex18-datasetA.svg')

    plt.show()    # Affichage du canevas MatPlotLib


if __name__ == "__main__":
    main()